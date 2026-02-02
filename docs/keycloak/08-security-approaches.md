# 🔐 API Gateway Security: GlobalFilter vs SecurityWebFilterChain

> Comparing two approaches for securing Spring Cloud Gateway with Keycloak

---

## 📋 Quick Answer

**Use `SecurityWebFilterChain`** - It's the **standard, recommended approach** from Spring Security team.

---

## 📊 Detailed Comparison

### **Approach 1: GlobalFilter (Manual)**

**How it works**:
```java
@Configuration
public class GlobalFilterAuthentication implements GlobalFilter {
    private final ReactiveJwtDecoder jwtDecoder;
    
    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        // Manually extract token
        // Manually validate JWT
        // Manually handle errors
    }
}
```

**Pros**:
- ✅ Full control over authentication logic
- ✅ Easy to understand for beginners
- ✅ Can add custom validation logic

**Cons**:
- ❌ More code to write and maintain
- ❌ Manual error handling
- ❌ Doesn't integrate with Spring Security features
- ❌ No automatic role extraction
- ❌ Missing security best practices (CSRF, CORS, etc.)

---

### **Approach 2: SecurityWebFilterChain (Standard)** ✅ **Recommended**

**How it works**:
```java
@Configuration
@EnableWebFluxSecurity
public class SecurityConfiguration {
    
    @Bean
    public SecurityWebFilterChain securityWebFilterChain(ServerHttpSecurity http) {
        http
            .csrf(ServerHttpSecurity.CsrfSpec::disable)
            .authorizeExchange(exchange -> exchange
                .pathMatchers("/actuator/health").permitAll()
                .anyExchange().authenticated()
            )
            .oauth2ResourceServer(oauth2 -> oauth2.jwt());
        
        return http.build();
    }
}
```

**Pros**:
- ✅ **Standard Spring Security pattern**
- ✅ **Less code** - Spring handles JWT validation automatically
- ✅ **Automatic role extraction** from JWT
- ✅ **Built-in security features** (CSRF, CORS, headers)
- ✅ **Better error handling** (401, 403 responses)
- ✅ **Reactive Security Context** - access user info anywhere
- ✅ **Method security** - Can use `@PreAuthorize` if needed
- ✅ **Better maintainability**

**Cons**:
- 🟡 Slightly more complex setup (but worth it)
- 🟡 Need to understand Spring Security concepts

---

## 🏗️ Current Implementation (SecurityWebFilterChain)

### **File Structure**:

```
api-gateway/
├── SecurityConfiguration.java           # Main security config
├── KeycloakRoleConverter.java          # Extract roles from JWT
└── AddUserInfoHeadersFilter.java       # Add user headers for downstream
```

---

### **1. SecurityConfiguration.java**

```java
@Configuration
@EnableWebFluxSecurity
public class SecurityConfiguration {

    @Bean
    public SecurityWebFilterChain securityWebFilterChain(ServerHttpSecurity http) {
        http
            .csrf(ServerHttpSecurity.CsrfSpec::disable)  // Disable CSRF for API
            .authorizeExchange(exchange -> exchange
                // Public endpoints
                .pathMatchers(HttpMethod.GET, "/actuator/health").permitAll()
                .pathMatchers(HttpMethod.GET, "/actuator/info").permitAll()
                
                // All other requests require authentication
                .anyExchange().authenticated()
            )
            .oauth2ResourceServer(oauth2 -> oauth2
                .jwt(jwt -> jwt
                    .jwtAuthenticationConverter(jwtAuthenticationConverter())
                )
            );

        return http.build();
    }

    private Converter<Jwt, Mono<AbstractAuthenticationToken>> jwtAuthenticationConverter() {
        JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
        converter.setJwtGrantedAuthoritiesConverter(new KeycloakRoleConverter());
        return new ReactiveJwtAuthenticationConverterAdapter(converter);
    }
}
```

**What it does**:
- ✅ Validates JWT automatically using Keycloak public keys
- ✅ Checks token signature, expiration, issuer
- ✅ Extracts roles from JWT
- ✅ Returns 401 for invalid tokens
- ✅ Allows `/actuator/health` without auth

---

### **2. KeycloakRoleConverter.java**

```java
public class KeycloakRoleConverter implements Converter<Jwt, Collection<GrantedAuthority>> {

    @Override
    public Collection<GrantedAuthority> convert(Jwt jwt) {
        // Extract realm roles from JWT: realm_access.roles
        Map<String, Object> realmAccess = jwt.getClaim("realm_access");
        
        if (realmAccess == null) {
            return Collections.emptyList();
        }

        List<String> roles = (List<String>) realmAccess.get("roles");
        
        // Convert to Spring Security authorities with "ROLE_" prefix
        return roles.stream()
                .map(role -> new SimpleGrantedAuthority("ROLE_" + role))
                .collect(Collectors.toList());
    }
}
```

**What it does**:
- Extracts roles from JWT `realm_access.roles`
- Converts to Spring Security `GrantedAuthority`
- Adds `ROLE_` prefix (e.g., `ADMIN` → `ROLE_ADMIN`)

**JWT structure**:
```json
{
  "realm_access": {
    "roles": ["ADMIN", "USER"]
  }
}
```

**After conversion**:
```java
authorities = ["ROLE_ADMIN", "ROLE_USER"]
```

---

### **3. AddUserInfoHeadersFilter.java**

```java
@Component
public class AddUserInfoHeadersFilter implements GlobalFilter, Ordered {

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        return ReactiveSecurityContextHolder.getContext()
                .map(SecurityContext::getAuthentication)
                .map(Authentication::getPrincipal)
                .cast(Jwt.class)
                .flatMap(jwt -> {
                    // Add user info to headers
                    ServerWebExchange mutatedExchange = exchange.mutate()
                            .request(request -> request.headers(headers -> {
                                headers.add("X-User-Id", jwt.getSubject());
                                headers.add("X-User-Name", jwt.getClaim("preferred_username"));
                                headers.add("X-User-Email", jwt.getClaim("email"));
                            }))
                            .build();
                    
                    return chain.filter(mutatedExchange);
                });
    }

    @Override
    public int getOrder() {
        return -100;  // After security filter
    }
}
```

**What it does**:
- Runs AFTER Spring Security validates JWT
- Extracts user info from authenticated JWT
- Adds headers for downstream services
- Downstream services can read `X-User-Id`, `X-User-Name`, etc.

---

## 🔄 Request Flow

```
1. Client → API Gateway
   GET /product/api/v1/products
   Authorization: Bearer eyJhbGc...

2. SecurityWebFilterChain
   - Extracts Bearer token
   - Fetches Keycloak public key (cached)
   - Validates JWT signature
   - Checks expiration & issuer
   - Extracts roles from realm_access.roles
   - Creates Authentication object
   - Stores in ReactiveSecurityContext

3. AddUserInfoHeadersFilter
   - Reads JWT from SecurityContext
   - Adds X-User-Id, X-User-Name, X-User-Email headers

4. Route to Microservice
   GET http://product-service/product/api/v1/products
   Authorization: Bearer eyJhbGc...
   X-User-Id: user-123
   X-User-Name: john
   X-User-Email: john@example.com

5. Microservice Response → Client
```

---

## 🎯 Key Differences

| Feature | GlobalFilter | SecurityWebFilterChain |
|---------|--------------|------------------------|
| **JWT Validation** | Manual | ✅ Automatic |
| **Role Extraction** | Manual | ✅ Automatic |
| **Error Handling** | Manual try-catch | ✅ Built-in 401/403 |
| **Security Context** | ❌ Not set | ✅ Available everywhere |
| **CORS Support** | Manual | ✅ Built-in |
| **CSRF Protection** | ❌ No | ✅ Optional |
| **Public Endpoints** | Manual regex | ✅ `.permitAll()` |
| **Code Lines** | ~80 lines | ~30 lines |
| **Maintainability** | 🟡 Medium | ✅ High |
| **Spring Security Integration** | ❌ No | ✅ Yes |

---

## 💡 Why SecurityWebFilterChain is Better

### **1. Automatic JWT Validation**

**GlobalFilter**:
```java
// Manual validation
return jwtDecoder.decode(token)
    .flatMap(jwt -> {
        // Check expiration
        if (jwt.getExpiresAt().isBefore(Instant.now())) {
            return Mono.error(new RuntimeException("Token expired"));
        }
        // Check issuer
        if (!jwt.getIssuer().equals(expectedIssuer)) {
            return Mono.error(new RuntimeException("Invalid issuer"));
        }
        return chain.filter(exchange);
    })
    .onErrorResume(e -> {
        exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
        return exchange.getResponse().setComplete();
    });
```

**SecurityWebFilterChain**:
```java
// Spring Security handles ALL of this automatically
.oauth2ResourceServer(oauth2 -> oauth2.jwt())
```

✅ **80% less code!**

---

### **2. Role-Based Access Control**

**GlobalFilter**:
```java
// Can't easily check roles
// Need manual role extraction and checking
```

**SecurityWebFilterChain**:
```java
.authorizeExchange(exchange -> exchange
    .pathMatchers("/admin/**").hasRole("ADMIN")
    .pathMatchers("/user/**").hasAnyRole("USER", "ADMIN")
    .anyExchange().authenticated()
)
```

✅ **Built-in role checking!**

---

### **3. Reactive Security Context**

**GlobalFilter**:
```java
// User info not available in downstream code
// Need to pass manually
```

**SecurityWebFilterChain**:
```java
// Access user anywhere in your code
@GetMapping("/api/profile")
public Mono<UserProfile> getProfile() {
    return ReactiveSecurityContextHolder.getContext()
        .map(SecurityContext::getAuthentication)
        .map(auth -> (Jwt) auth.getPrincipal())
        .map(jwt -> userService.findByKeycloakId(jwt.getSubject()));
}
```

✅ **User info available everywhere!**

---

### **4. Better Error Responses**

**GlobalFilter**:
```java
// Manual error handling
exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
return exchange.getResponse().setComplete();
```

**SecurityWebFilterChain**:
```json
// Automatic detailed error response
{
  "error": "invalid_token",
  "error_description": "An error occurred while attempting to decode the Jwt: Signed JWT rejected: Invalid signature"
}
```

✅ **Better debugging!**

---

## 🚀 When to Use Each Approach

### **Use GlobalFilter** if:
- ❌ You need very custom authentication logic (rare)
- ❌ You're not using Spring Security anywhere else (unusual)
- ❌ You want to learn how JWT validation works (educational)

### **Use SecurityWebFilterChain** if: ✅ **Recommended**
- ✅ You want standard OAuth2 Resource Server pattern
- ✅ You want less code and maintenance
- ✅ You want built-in security features
- ✅ You want to follow Spring Security best practices
- ✅ **Any production application** (99% of cases)

---

## 📝 Migration Guide

### **If you currently have GlobalFilter**:

**Step 1**: Add SecurityConfiguration
```java
@Configuration
@EnableWebFluxSecurity
public class SecurityConfiguration {
    @Bean
    public SecurityWebFilterChain securityWebFilterChain(ServerHttpSecurity http) {
        // ... (see above)
    }
}
```

**Step 2**: Add KeycloakRoleConverter
```java
public class KeycloakRoleConverter implements Converter<Jwt, Collection<GrantedAuthority>> {
    // ... (see above)
}
```

**Step 3**: Add AddUserInfoHeadersFilter (if needed)
```java
@Component
public class AddUserInfoHeadersFilter implements GlobalFilter {
    // ... (see above)
}
```

**Step 4**: Delete old GlobalFilterAuthentication
```bash
rm GlobalFilterAuthentication.java
```

**Step 5**: Test
```bash
# Get token
curl -X POST "http://localhost:8765/realms/authentication-service/protocol/openid-connect/token" \
  -d "grant_type=password" \
  -d "client_id=web-app" \
  -d "username=john" \
  -d "password=123456"

# Call API
curl -X GET "http://localhost:9191/product/api/v1/products" \
  -H "Authorization: Bearer $TOKEN"
```

---

## ✅ Summary

| Aspect | Winner |
|--------|--------|
| **Less Code** | ✅ SecurityWebFilterChain |
| **Standard Pattern** | ✅ SecurityWebFilterChain |
| **Maintainability** | ✅ SecurityWebFilterChain |
| **Built-in Features** | ✅ SecurityWebFilterChain |
| **Spring Integration** | ✅ SecurityWebFilterChain |
| **Production Ready** | ✅ SecurityWebFilterChain |

**Conclusion**: **Use `SecurityWebFilterChain`** - It's simpler, more secure, and follows Spring Security best practices!

---

## 📚 Additional Resources

- [Spring Security Reference](https://docs.spring.io/spring-security/reference/reactive/oauth2/resource-server/jwt.html)
- [Spring Cloud Gateway Security](https://spring.io/guides/gs/gateway)
- [Keycloak Spring Security Adapter](https://www.keycloak.org/docs/latest/securing_apps/#_spring_security_adapter)
