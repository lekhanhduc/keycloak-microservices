# 🔌 Keycloak OpenID Connect APIs

> Detailed explanation of endpoints in `.well-known/openid-configuration`

---

## 📋 Table of Contents

- [Discovery Endpoint](#discovery-endpoint)
- [Core Endpoints Overview](#core-endpoints-overview)
- [Authentication & Authorization](#authentication--authorization)
- [Token Management](#token-management)
- [User Information](#user-information)
- [Session Management](#session-management)
- [Advanced Features](#advanced-features)

---

## Discovery Endpoint

### `.well-known/openid-configuration`

**URL**: `http://localhost:8765/realms/authentication-service/.well-known/openid-configuration`

**What is it**: **OpenID Connect Discovery** - Metadata endpoint containing all realm configuration

**Purpose**:
- Auto-discovery of all available endpoints
- No need to hardcode URLs in your application
- Check which features the realm supports
- Standard way to configure OAuth2/OIDC clients

**Example**:
```javascript
// NextAuth.js automatically fetches this config
const response = await fetch(
  'http://localhost:8765/realms/authentication-service/.well-known/openid-configuration'
);
const config = await response.json();
// → Get authorization_endpoint, token_endpoint, jwks_uri, etc.
```

---

## Core Endpoints Overview

**Quick reference for the most important endpoints:**

| Endpoint | Purpose | When to Use |
|----------|---------|-------------|
| **`issuer`** | Token issuer identifier | Validate JWT `iss` claim |
| **`authorization_endpoint`** | Login page URL | Redirect users to login |
| **`token_endpoint`** | Exchange code for tokens | After successful login |
| **`userinfo_endpoint`** | Get user profile | Fetch user details |
| **`end_session_endpoint`** | Logout URL | Logout users |
| **`jwks_uri`** | Public keys for JWT verification | Verify JWT signatures |
| **`introspection_endpoint`** | Validate tokens | Check if token is still valid |
| **`revocation_endpoint`** | Revoke tokens | Invalidate refresh tokens |
| **`check_session_iframe`** | Session status checker | Monitor SSO session |

---

## Authentication & Authorization

### 1. `issuer`

**Value**: `"http://localhost:8765/realms/authentication-service"`

**What is it**: **Token Issuer Identifier** - Unique identifier of your Keycloak realm

**Purpose**:
- Identifies who issued the JWT tokens
- Used to validate the `iss` claim in JWT tokens
- Prevents token replay attacks from other realms

**How it works**:
```javascript
// JWT token contains:
{
  "iss": "http://localhost:8765/realms/authentication-service",  // ← Must match issuer
  "sub": "user-123",
  "exp": 1700000000,
  // ...
}

// Backend validation:
if (token.iss !== "http://localhost:8765/realms/authentication-service") {
  throw new Error("Invalid issuer!");
}
```

**⚠️ Important**: Issuer must match EXACTLY (including protocol, port, realm name)

---

### 2. `authorization_endpoint`

**URL**: `http://localhost:8765/realms/authentication-service/protocol/openid-connect/auth`

**What is it**: **Login Page** - Where users enter username/password

**When to use**: **Step 1** of Authorization Code Flow

**Flow**:
```
Frontend redirects user to:
GET /realms/authentication-service/protocol/openid-connect/auth?
  response_type=code
  &client_id=web-app
  &redirect_uri=http://localhost:3000/callback
  &scope=openid email profile
  &code_challenge=ABC123  (PKCE)
  
User enters username/password
  ↓
Keycloak validates credentials
  ↓
Redirect back: http://localhost:3000/callback?code=XYZ789
```

**Parameters**:
- `response_type`: `code` (Authorization Code Flow)
- `client_id`: Your client ID (e.g., `web-app`)
- `redirect_uri`: Where to redirect after login
- `scope`: Data to request (`openid email profile roles`)
- `code_challenge`: PKCE code (security)

**Example (Next.js)**:
```javascript
// User clicks "Login"
const loginUrl = 
  "http://localhost:8765/realms/authentication-service/protocol/openid-connect/auth?" +
  "response_type=code&" +
  "client_id=web-app&" +
  "redirect_uri=http://localhost:3000/api/auth/callback&" +
  "scope=openid email profile";

window.location.href = loginUrl;  // Redirect to Keycloak login
```

---

### 3. `token_endpoint`

**URL**: `http://localhost:8765/realms/authentication-service/protocol/openid-connect/token`

**What is it**: **Token Exchange** - Exchange authorization code for tokens

**When to use**: **Step 2** after receiving the code from login

**Flow**:
```
POST /realms/authentication-service/protocol/openid-connect/token
Content-Type: application/x-www-form-urlencoded

Body:
  grant_type=authorization_code
  code=XYZ789
  redirect_uri=http://localhost:3000/callback
  client_id=web-app
  code_verifier=...  (PKCE)

Response:
{
  "access_token": "eyJhbGc...",      // Use for API calls
  "refresh_token": "eyJhbGc...",     // Use to get new access token
  "id_token": "eyJhbGc...",          // User identity info
  "expires_in": 300,                 // 5 minutes
  "token_type": "Bearer"
}
```

**Grant types supported** (from `grant_types_supported`):
- `authorization_code`: Standard OAuth2 flow (✅ Recommended)
- `refresh_token`: Refresh access token
- `client_credentials`: Machine-to-machine (M2M)
- `password`: Direct access grants (⚠️ Not recommended for production)
- `implicit`: Deprecated (❌ Never use)
- Device code, Token exchange, CIBA (special cases)

---

## Token Management

### 4. `introspection_endpoint`

**URL**: `http://localhost:8765/realms/authentication-service/protocol/openid-connect/token/introspect`

**What is it**: **Token Validation** - Check if a token is valid and active

**When to use**: 
- Backend wants to validate token in real-time
- Check if token has been revoked
- Get token metadata (roles, expiration, etc.)

**Flow**:
```
POST /realms/authentication-service/protocol/openid-connect/token/introspect
Authorization: Basic base64(client_id:client_secret)
Content-Type: application/x-www-form-urlencoded

Body:
  token=eyJhbGc...

Response:
{
  "active": true,
  "sub": "user-id-123",
  "username": "john",
  "email": "john@example.com",
  "realm_access": {
    "roles": ["USER", "ADMIN"]
  },
  "exp": 1700000000,
  "iat": 1699999700,
  "client_id": "web-app"
}
```

**When to use introspection**:
- ✅ High-security scenarios (banking, healthcare)
- ✅ Need to check if token was revoked
- ❌ Don't use for every API call (performance overhead)
- ❌ For standard apps, JWT verification is enough

---

## User Information

### 5. `userinfo_endpoint`

**URL**: `http://localhost:8765/realms/authentication-service/protocol/openid-connect/userinfo`

**What is it**: **User Profile** - Get detailed user information using access token

**When to use**: 
- Need user profile data (name, email, etc.)
- After successful login
- Update user info in your database

**Flow**:
```
GET /realms/authentication-service/protocol/openid-connect/userinfo
Authorization: Bearer eyJhbGc...  (← Access token)

Response:
{
  "sub": "user-id-123",
  "preferred_username": "john",
  "email": "john@example.com",
  "email_verified": true,
  "name": "John Doe",
  "given_name": "John",
  "family_name": "Doe"
}
```

**Example (Backend)**:
```java
@GetMapping("/api/profile")
public UserProfile getProfile(@AuthenticationPrincipal Jwt jwt) {
    String accessToken = jwt.getTokenValue();
    
    // Call Keycloak userinfo endpoint
    ResponseEntity<UserInfo> response = restTemplate.exchange(
        "http://localhost:8765/realms/authentication-service/protocol/openid-connect/userinfo",
        HttpMethod.GET,
        new HttpEntity<>(createHeaders(accessToken)),
        UserInfo.class
    );
    
    return response.getBody();
}
```

**Claims returned** (from `claims_supported`):
- `sub`: User ID (unique identifier)
- `preferred_username`: Username
- `email`: Email address
- `name`, `given_name`, `family_name`: Full name components
- `email_verified`: Email verification status
- Custom claims you've configured

---

## Session Management

### 6. `end_session_endpoint`

**URL**: `http://localhost:8765/realms/authentication-service/protocol/openid-connect/logout`

**What is it**: **Logout Endpoint** - Terminate user session in Keycloak

**When to use**: User clicks "Logout" button

**Flow**:
```
// Option 1: Redirect logout
GET /realms/authentication-service/protocol/openid-connect/logout?
  id_token_hint=eyJhbGc...  (← ID token)
  &post_logout_redirect_uri=http://localhost:3000

User redirected to Keycloak
  ↓
Keycloak terminates session
  ↓
Redirect back to: http://localhost:3000
```

**Example (Next.js)**:
```javascript
// Logout function
const logout = async () => {
  const idToken = session.idToken;  // From NextAuth session
  
  // 1. Clear local session
  await signOut({ redirect: false });
  
  // 2. Logout from Keycloak (SSO)
  const logoutUrl = 
    "http://localhost:8765/realms/authentication-service/protocol/openid-connect/logout?" +
    `id_token_hint=${idToken}&` +
    `post_logout_redirect_uri=${encodeURIComponent('http://localhost:3000')}`;
  
  window.location.href = logoutUrl;
};
```

**⚠️ Important**: 
- Always include `id_token_hint` for security
- Logout from Keycloak terminates SSO session (affects all apps)
- `post_logout_redirect_uri` must be in client's "Valid post logout redirect URIs"

---

### 7. `frontchannel_logout_supported` & `frontchannel_logout_session_supported`

**Values**: `true`, `true`

**What is it**: **Front-channel Logout** - Browser-based logout mechanism

**How it works**:
```
User logs out from App A
  ↓
Keycloak sends logout to browser
  ↓
Browser automatically logs out from App B, App C (via iframe/redirect)
  ↓
All apps in SSO session are logged out
```

**Use case**: Single Sign-Out (SSO) - Logout from one app logs out all apps

**Configuration**:
- Enable in Client settings → "Front channel logout"
- Set "Front channel logout URL" for each client

---

### 8. `jwks_uri`

**URL**: `http://localhost:8765/realms/authentication-service/protocol/openid-connect/certs`

**What is it**: **JSON Web Key Set** - Public keys for verifying JWT signatures

**When to use**: Backend verifies JWT token signatures

**Response**:
```json
{
  "keys": [
    {
      "kid": "key-id-123",
      "kty": "RSA",
      "alg": "RS256",
      "use": "sig",
      "n": "public-key-modulus...",
      "e": "AQAB"
    }
  ]
}
```

**How it works**:
```
1. Backend receives JWT token from frontend
2. Backend fetches public keys from jwks_uri
3. Backend verifies token signature using public key
4. If signature valid → Token is authentic
```

**Example (Spring Boot)**:
```yaml
spring:
  security:
    oauth2:
      resourceserver:
        jwt:
          # Spring auto-fetches public keys from jwks_uri
          jwk-set-uri: http://localhost:8765/realms/authentication-service/protocol/openid-connect/certs
```

**Supported algorithms** (from `id_token_signing_alg_values_supported`):
- **RS256** (Recommended): RSA with SHA-256
- **ES256**: ECDSA with SHA-256
- **PS256**: RSA-PSS with SHA-256
- And more (EdDSA, HS256, etc.)

---

### 9. `check_session_iframe`

**URL**: `http://localhost:8765/realms/authentication-service/protocol/openid-connect/login-status-iframe.html`

**What is it**: **Session Monitor** - Check if user's SSO session is still active

**When to use**: 
- Monitor session status in real-time
- Detect when user logs out from another app
- Implement "Session expired" notification

**How it works**:
```html
<!-- Frontend embeds invisible iframe -->
<iframe 
  src="http://localhost:8765/realms/authentication-service/protocol/openid-connect/login-status-iframe.html"
  style="display:none"
></iframe>

<script>
// Periodically check session status
setInterval(() => {
  iframe.contentWindow.postMessage(
    sessionState,  // From ID token
    'http://localhost:8765'
  );
}, 5000);  // Check every 5 seconds

// Listen for session changes
window.addEventListener('message', (event) => {
  if (event.data === 'changed') {
    // Session expired or user logged out
    alert('Session expired! Please login again.');
    logout();
  }
});
</script>
```

**Use case**: 
- Real-time session monitoring
- Auto-logout when session expires
- Synchronize login state across browser tabs
GET /realms/microservices-realm/protocol/openid-connect/userinfo
Authorization: Bearer eyJhbGc...

Response:
{
  "sub": "user-id-123",
  "preferred_username": "john",
  "email": "john@example.com",
  "email_verified": true,
  "name": "John Doe",
  "given_name": "John",
  "family_name": "Doe"
}
```

**Claims hỗ trợ**:
- `sub`: User ID
- `preferred_username`: Username
- `email`: Email
- `name`, `given_name`, `family_name`: Tên
- `auth_time`: Thời gian login
- Custom claims (role, department, etc.)

---

## Session Management

### 6. `end_session_endpoint`

**URL**: `/protocol/openid-connect/logout`

**Là gì**: **Logout** - Đăng xuất user khỏi Keycloak

**Dùng khi nào**: User click "Logout"

**Flow**:
```
GET /realms/microservices-realm/protocol/openid-connect/logout?
  id_token_hint=eyJhbGc...
  &post_logout_redirect_uri=http://localhost:3000

User logout khỏi Keycloak
  ↓
Session bị kill
  ↓
Redirect về: http://localhost:3000
```

**Parameters**:
- `id_token_hint`: ID token (optional nhưng khuyến nghị)
- `post_logout_redirect_uri`: URL redirect về sau logout

---

### 7. `check_session_iframe`

**URL**: `/protocol/openid-connect/login-status-iframe.html`

**Là gì**: **Session monitoring** - IFrame để check session còn active không

**Dùng khi nào**: Single Page Apps cần detect session changes

**Flow**:
```
Frontend embed iframe:
<iframe src="http://localhost:8765/realms/.../login-status-iframe.html">

IFrame postMessage:
  - "changed": Session thay đổi
  - "unchanged": Session còn active
  - "error": Có lỗi

Frontend nhận message:
  → Nếu "changed" → Tự động refresh token hoặc logout
```

---

## Advanced Features

### 8. `jwks_uri`

**URL**: `/protocol/openid-connect/certs`

**Là gì**: **Public keys** - Danh sách public keys để verify JWT tokens

**Dùng khi nào**: Backend verify JWT token signature

**Flow**:
```
Backend nhận token từ frontend
  ↓
Fetch public keys:
GET /realms/microservices-realm/protocol/openid-connect/certs

Response:
{
  "keys": [
    {
      "kid": "key-id-123",
      "kty": "RSA",
      "alg": "RS256",
      "use": "sig",
      "n": "public-key-modulus...",
      "e": "AQAB"
    }
  ]
}
  ↓
Backend dùng public key verify token signature
  ↓
Nếu signature đúng → Token hợp lệ
```

**Spring Boot tự động làm**:
```yaml
spring:
  security:
    oauth2:
      resourceserver:
        jwt:
          jwk-set-uri: http://localhost:8765/realms/.../certs
```

---

### 9. `device_authorization_endpoint`

**URL**: `/protocol/openid-connect/auth/device`

**Là gì**: **Device Flow** - Login cho Smart TV, IoT

**Dùng khi nào**: Devices không có browser

**Flow**:
```
Smart TV:
POST /realms/.../protocol/openid-connect/auth/device
  client_id=tv-app

Response:
{
  "device_code": "ABC123",
  "user_code": "WDJB-MJHT",
  "verification_uri": "http://localhost:8765/device",
  "expires_in": 600
}

TV hiển thị:
  "Vào http://localhost:8765/device và nhập: WDJB-MJHT"

User mở phone → Nhập code → Approve

TV polling:
POST /protocol/openid-connect/token
  grant_type=urn:ietf:params:oauth:grant-type:device_code
  device_code=ABC123

Response (nếu user đã approve):
{
  "access_token": "...",
  "refresh_token": "..."
}
```

---

### 10. `backchannel_authentication_endpoint`

**URL**: `/protocol/openid-connect/ext/ciba/auth`

**Là gì**: **CIBA** - Client Initiated Backchannel Authentication (push notification approve)

**Dùng khi nào**: Banking ATM, passwordless authentication

**Flow**:
```
ATM:
POST /realms/.../ext/ciba/auth
  login_hint=user@example.com
  binding_message=Withdraw $100

Response:
{
  "auth_req_id": "req-123",
  "expires_in": 120
}

Keycloak push notification → User's phone
  "ATM withdrawal $100. Approve?"

User approve trên phone

ATM polling:
POST /protocol/openid-connect/token
  grant_type=urn:openid:params:grant-type:ciba
  auth_req_id=req-123

Response:
{
  "access_token": "...",
  "refresh_token": "..."
}
```

---

### 11. `pushed_authorization_request_endpoint`

**URL**: `/protocol/openid-connect/ext/par/request`

**Là gì**: **PAR (Pushed Authorization Request)** - Gửi authorization request qua backend (bảo mật hơn)

**Dùng khi nào**: High-security apps

**Flow**:
```
Backend (thay vì frontend):
POST /realms/.../ext/par/request
  client_id=web-app
  client_secret=secret
  response_type=code
  redirect_uri=...
  scope=openid

Response:
{
  "request_uri": "urn:ietf:params:oauth:request_uri:abc123",
  "expires_in": 60
}

Frontend redirect:
GET /protocol/openid-connect/auth?
  client_id=web-app
  &request_uri=urn:ietf:params:oauth:request_uri:abc123
```

**Lợi ích**: Parameters không lộ trên URL (bảo mật)

---

### 12. `registration_endpoint`

**URL**: `/clients-registrations/openid-connect`

**Là gì**: **Dynamic Client Registration** - Tự động tạo client qua API

**Dùng khi nào**: Multi-tenant systems

**Flow**:
```
POST /realms/.../clients-registrations/openid-connect
Authorization: Bearer <initial-access-token>
Content-Type: application/json

Body:
{
  "client_name": "My App",
  "redirect_uris": ["http://localhost:3000/callback"]
}

Response:
{
  "client_id": "generated-client-id",
  "client_secret": "generated-secret",
  "redirect_uris": ["http://localhost:3000/callback"]
}
```

---

## Scopes Supported

**`scopes_supported`**: Các scopes có thể request

| Scope | Mô tả | Claims trả về |
|-------|-------|---------------|
| **openid** | Bắt buộc cho OIDC | `sub` (user ID) |
| **email** | Email info | `email`, `email_verified` |
| **profile** | Profile info | `name`, `given_name`, `family_name`, `preferred_username` |
| **roles** | User roles | Custom claim `roles` |
| **offline_access** | Offline token | Long-lived refresh token |
| **address** | Address info | `address` |
| **phone** | Phone info | `phone_number` |

**Ví dụ**:
```
Request với scope:
  scope=openid email profile roles

Access token chứa:
{
  "sub": "user-123",
  "email": "john@example.com",
  "preferred_username": "john",
  "name": "John Doe",
  "roles": ["USER", "ADMIN"]
}
```

---

## Code Challenge Methods (PKCE)

**`code_challenge_methods_supported`**: `["plain", "S256"]`

**Là gì**: PKCE (Proof Key for Code Exchange) - Bảo mật cho public clients

**Flow**:
```
1. Frontend tạo code_verifier (random string)
2. Hash code_verifier → code_challenge (SHA256)
3. Authorization request với code_challenge
4. Token request với code_verifier
5. Keycloak verify: hash(code_verifier) == code_challenge?
```

**Recommend**: Dùng `S256` (SHA256 hash)

---

## Algorithms Supported

### ID Token Signing:

**`id_token_signing_alg_values_supported`**:
- **RS256**: RSA with SHA-256 (Recommended)
- **ES256**: ECDSA with SHA-256
- **HS256**: HMAC with SHA-256 (symmetric)

**Recommend**: **RS256** (asymmetric, an toàn hơn)

---

## 🎯 APIs Quan Trọng Nhất

### Cho Frontend (Next.js):

```
1. authorization_endpoint    → Redirect user login
2. token_endpoint           → Đổi code → tokens
3. userinfo_endpoint        → Lấy user info
4. end_session_endpoint     → Logout
5. jwks_uri                 → Verify tokens (tự động)
```

### Cho Backend (Spring Boot):

```
1. jwks_uri                 → Verify JWT signature
2. introspection_endpoint   → Check token validity (optional)
3. userinfo_endpoint        → Get user details (optional)
```

### Cho Testing (Postman):

```
1. authorization_endpoint   → Login flow
2. token_endpoint          → Get tokens
3. introspection_endpoint  → Check tokens
4. revocation_endpoint     → Revoke tokens
```

---

## 🔗 Tổng Kết

**OpenID Connect Discovery** = **Single source of truth** cho tất cả endpoints

**Lợi ích**:
- ✅ Tự động discovery (không hardcode URLs)
- ✅ Biết realm hỗ trợ features gì
- ✅ Dễ migrate giữa environments (dev/prod)

**NextAuth.js & Spring Security tự động fetch config này!**

---

[← Quay lại](./README.md)
