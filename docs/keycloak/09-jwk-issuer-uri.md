# 🔑 JWT Validation: jwk-set-uri vs issuer-uri

> Hiểu rõ về 2 thuộc tính quan trọng trong Spring Security OAuth2 Resource Server

---

## 📋 Mục Lục

- [Tổng quan](#tổng-quan)
- [jwk-set-uri - Public Keys](#jwk-set-uri---public-keys)
- [issuer-uri - Token Issuer](#issuer-uri---token-issuer)
- [Mối quan hệ giữa 2 thuộc tính](#mối-quan-hệ-giữa-2-thuộc-tính)
- [Có thể chỉ dùng 1 không?](#có-thể-chỉ-dùng-1-không)
- [Best Practices](#best-practices)

---

## Tổng quan

### Configuration hiện tại:

```yaml
spring:
  security:
    oauth2:
      resourceserver:
        jwt:
          jwk-set-uri: http://localhost:8765/realms/authentication-service/protocol/openid-connect/certs
          issuer-uri: http://localhost:8765/realms/authentication-service
```

### Tại sao cần 2 thuộc tính?

| Thuộc tính | Mục đích | Vai trò |
|-----------|----------|---------|
| **`jwk-set-uri`** | Xác minh **chữ ký JWT** | Tải public keys để verify signature |
| **`issuer-uri`** | Xác minh **nguồn gốc token** | Validate `iss` claim + auto-discovery |

**Cả 2 cùng đảm bảo JWT an toàn!** ✅

---

## jwk-set-uri - Public Keys

### Là gì?

**JWK Set URI** (JSON Web Key Set URI) = URL để Spring Boot **tải public keys** của Keycloak để verify chữ ký JWT.

### URL đầy đủ:

```
http://localhost:8765/realms/authentication-service/protocol/openid-connect/certs
```

### Khi truy cập URL này, bạn sẽ thấy:

```json
{
  "keys": [
    {
      "kid": "FJ86GcF3jTbNLOco4NvZkUCIUmfYCqoqtOQeMfbhNlE",
      "kty": "RSA",
      "alg": "RS256",
      "use": "sig",
      "n": "xGOr-H7A2Jx...very-long-public-key-modulus...",
      "e": "AQAB",
      "x5c": ["MIICmzCCAYMCBgGT..."],
      "x5t": "...",
      "x5t#S256": "..."
    },
    {
      "kid": "another-key-id",
      "kty": "RSA",
      "alg": "RS256",
      ...
    }
  ]
}
```

**Giải thích**:
- `kid` (Key ID): ID duy nhất của key
- `kty` (Key Type): Loại key (RSA, EC, etc.)
- `alg` (Algorithm): Thuật toán (RS256, RS384, etc.)
- `n` (Modulus): Public key modulus (phần chính của RSA public key)
- `e` (Exponent): Public exponent (thường là "AQAB" = 65537)

---

### Luồng hoạt động:

```
┌─────────────────────────────────────────────────────────────┐
│ Step 1: Client gửi JWT token                                │
│ Authorization: Bearer eyJhbGciOiJSUzI1NiIsInR5cCI6IkpXVCIs... │
└─────────────────────────────────────────────────────────────┘
                          ↓
┌─────────────────────────────────────────────────────────────┐
│ Step 2: Spring Boot phân tích JWT header                    │
│ {                                                           │
│   "alg": "RS256",                                          │
│   "typ": "JWT",                                            │
│   "kid": "FJ86GcF3jTbNLOco4NvZkUCIUmfYCqoqtOQeMfbhNlE"    │
│ }                                                           │
└─────────────────────────────────────────────────────────────┘
                          ↓
┌─────────────────────────────────────────────────────────────┐
│ Step 3: Spring Boot tải public keys từ jwk-set-uri         │
│ GET http://localhost:8765/.../certs                        │
│                                                             │
│ (Kết quả được CACHE - không gọi mỗi request)              │
└─────────────────────────────────────────────────────────────┘
                          ↓
┌─────────────────────────────────────────────────────────────┐
│ Step 4: Tìm public key khớp với kid                        │
│ kid từ JWT: "FJ86GcF3..."                                  │
│ kid từ JWK: "FJ86GcF3..." ✅ MATCH!                        │
│                                                             │
│ Public Key: RSA { n: "xGOr...", e: "AQAB" }               │
└─────────────────────────────────────────────────────────────┘
                          ↓
┌─────────────────────────────────────────────────────────────┐
│ Step 5: Verify chữ ký JWT                                  │
│                                                             │
│ JWT Signature = RSA-SHA256(header + payload, private_key)  │
│                                                             │
│ Verification:                                               │
│   verify(signature, header + payload, public_key)          │
│                                                             │
│   ✅ Signature hợp lệ → Token thật (do Keycloak issue)    │
│   ❌ Signature sai → Token giả/bị sửa đổi                 │
└─────────────────────────────────────────────────────────────┘
```

---

### Tại sao cần jwk-set-uri?

#### ✅ Bảo mật chữ ký số:

**Asymmetric Cryptography (RSA)**:
```
Keycloak:
  - Private Key (bí mật) → Ký JWT
  - Public Key (công khai) → Verify JWT

API Gateway:
  - Chỉ cần Public Key
  - KHÔNG cần Private Key
  - KHÔNG cần Client Secret
```

**Lợi ích**:
- ✅ **Không chia sẻ secret** - Public key là công khai
- ✅ **Verify offline** - Không cần gọi Keycloak mỗi request
- ✅ **Performance cao** - Public keys được cache
- ✅ **Chống giả mạo** - Chỉ Keycloak có private key để ký

---

#### ✅ Ví dụ thực tế:

**JWT Token**:
```
eyJhbGciOiJSUzI1NiIsInR5cCI6IkpXVCIsImtpZCI6IkZKODZHY0YzalRiTkxPY280TnZaa1VDSVV...
```

**Decoded Header**:
```json
{
  "alg": "RS256",
  "typ": "JWT",
  "kid": "FJ86GcF3jTbNLOco4NvZkUCIUmfYCqoqtOQeMfbhNlE"
}
```

**Decoded Payload**:
```json
{
  "sub": "user-123",
  "iss": "http://localhost:8765/realms/authentication-service",
  "exp": 1700000000,
  "iat": 1699999700,
  "realm_access": {
    "roles": ["USER", "ADMIN"]
  }
}
```

**Signature** (binary data):
```
Chữ ký RSA được tạo bởi:
  RSA-SHA256(header + "." + payload, Keycloak_Private_Key)
```

**Verification**:
```java
// Spring Boot tự động làm:
PublicKey publicKey = getPublicKeyByKid("FJ86GcF3...");
boolean isValid = RSA.verify(
    header + "." + payload,
    signature,
    publicKey
);

if (isValid) {
    // Token thật ✅
} else {
    // Token giả ❌ → Return 401
}
```

---

## issuer-uri - Token Issuer

### Là gì?

**Issuer URI** = URL gốc của Keycloak realm - dùng để:
1. **Validate `iss` claim** trong JWT
2. **Auto-discovery** các endpoints của Keycloak

### URL đầy đủ:

```
http://localhost:8765/realms/authentication-service
```

---

### Auto-Discovery Process:

#### Step 1: Spring Boot tự động gọi Discovery Endpoint

```
GET http://localhost:8765/realms/authentication-service/.well-known/openid-configuration
```

#### Step 2: Nhận cấu hình từ Keycloak

```json
{
  "issuer": "http://localhost:8765/realms/authentication-service",
  "authorization_endpoint": "http://localhost:8765/realms/authentication-service/protocol/openid-connect/auth",
  "token_endpoint": "http://localhost:8765/realms/authentication-service/protocol/openid-connect/token",
  "userinfo_endpoint": "http://localhost:8765/realms/authentication-service/protocol/openid-connect/userinfo",
  "end_session_endpoint": "http://localhost:8765/realms/authentication-service/protocol/openid-connect/logout",
  "jwks_uri": "http://localhost:8765/realms/authentication-service/protocol/openid-connect/certs",
  "introspection_endpoint": "http://localhost:8765/realms/authentication-service/protocol/openid-connect/token/introspect",
  "revocation_endpoint": "http://localhost:8765/realms/authentication-service/protocol/openid-connect/revoke",
  "grant_types_supported": ["authorization_code", "refresh_token", "client_credentials", "password"],
  "response_types_supported": ["code", "id_token", "token"],
  "subject_types_supported": ["public"],
  "id_token_signing_alg_values_supported": ["RS256"],
  "scopes_supported": ["openid", "email", "profile", "roles"]
}
```

#### Step 3: Spring Boot tự động cấu hình

```java
// Spring Boot tự động làm:
String jwksUri = discoveryDocument.get("jwks_uri");
String issuer = discoveryDocument.get("issuer");

// Lưu vào config
config.setJwkSetUri(jwksUri);
config.setIssuer(issuer);
```

---

### Validate iss claim:

#### JWT chứa iss claim:

```json
{
  "iss": "http://localhost:8765/realms/authentication-service",
  "sub": "user-123",
  "exp": 1700000000,
  ...
}
```

#### Spring Boot validates:

```java
// Tự động validate
String jwtIssuer = jwt.getClaim("iss");
String expectedIssuer = issuerUri;

if (!jwtIssuer.equals(expectedIssuer)) {
    throw new JwtValidationException("Invalid issuer");
    // → Return 401 Unauthorized
}
```

---

### Tại sao cần issuer-uri?

#### ✅ Ngăn chặn Token Replay Attack:

**Scenario**: Hacker lấy token từ realm khác

```
Realm A: http://localhost:8765/realms/realm-A
Realm B: http://localhost:8765/realms/realm-B

Token từ Realm A:
{
  "iss": "http://localhost:8765/realms/realm-A",
  "sub": "hacker-123",
  ...
}

API Gateway config:
  issuer-uri: http://localhost:8765/realms/realm-B

Kết quả: Token bị REJECT ❌
  → jwt.iss (realm-A) ≠ issuer-uri (realm-B)
```

#### ✅ Auto-discovery tiện lợi:

**Không cần hardcode URLs**:
```yaml
# Chỉ cần issuer-uri
spring:
  security:
    oauth2:
      resourceserver:
        jwt:
          issuer-uri: http://localhost:8765/realms/authentication-service
          # Spring tự tìm jwks_uri, token_endpoint, etc.
```

**Spring Boot tự động biết**:
- `jwks_uri` để tải public keys
- `authorization_endpoint` để redirect login
- `token_endpoint` để lấy tokens
- `userinfo_endpoint` để lấy user profile
- Tất cả các endpoints khác

---

## Mối quan hệ giữa 2 thuộc tính

### Diagram tổng quan:

```
┌─────────────────────────────────────────────────────────────┐
│                    application.yaml                          │
│                                                               │
│  spring:                                                      │
│    security:                                                  │
│      oauth2:                                                  │
│        resourceserver:                                        │
│          jwt:                                                 │
│            issuer-uri: http://.../authentication-service    │
│            jwk-set-uri: http://...​/certs                     │
└─────────────────────────────────────────────────────────────┘
                          ↓
          ┌───────────────┴───────────────┐
          ↓                               ↓
┌─────────────────────┐       ┌─────────────────────┐
│   issuer-uri        │       │   jwk-set-uri       │
│                     │       │                     │
│ 1. Auto-discovery   │       │ 1. Tải public keys  │
│    /.well-known/... │       │                     │
│                     │       │ 2. Cache keys       │
│ 2. Validate iss     │       │                     │
│    claim in JWT     │       │ 3. Verify signature │
│                     │       │                     │
│ 3. Prevent replay   │       │ 4. Ensure authentic │
│    attacks          │       │                     │
└─────────────────────┘       └─────────────────────┘
```

### Cách hoạt động cùng nhau:

**Khi Spring Boot khởi động**:
```
1. Đọc issuer-uri từ config
   ↓
2. Gọi Discovery endpoint
   GET {issuer-uri}/.well-known/openid-configuration
   ↓
3. Lấy jwks_uri từ Discovery
   (hoặc dùng jwk-set-uri nếu đã config)
   ↓
4. Tải public keys từ jwks_uri
   ↓
5. Cache public keys trong memory
```

**Khi JWT request đến**:
```
1. Extract Bearer token from Authorization header
   ↓
2. Decode JWT header → Lấy kid
   ↓
3. Tìm public key từ cache theo kid
   ↓
4. Verify JWT signature bằng public key
   ↓
5. Validate iss claim == issuer-uri
   ↓
6. Validate exp (expiration)
   ↓
7. Tất cả OK → Request được phép ✅
```

---

## Có thể chỉ dùng 1 không?

### Option 1: CHỈ dùng `issuer-uri` ✅ (Khuyến nghị)

```yaml
spring:
  security:
    oauth2:
      resourceserver:
        jwt:
          issuer-uri: http://localhost:8765/realms/authentication-service
          # KHÔNG cần jwk-set-uri
```

**Spring Boot sẽ tự động**:
1. ✅ Fetch Discovery Document từ `{issuer-uri}/.well-known/openid-configuration`
2. ✅ Tự động tìm `jwks_uri` trong Discovery
3. ✅ Tải public keys từ `jwks_uri`
4. ✅ Validate `iss` claim

**Lợi ích**:
- ✅ **Đơn giản** - Chỉ 1 dòng config
- ✅ **Linh hoạt** - Nếu Keycloak đổi certs URL, vẫn hoạt động
- ✅ **Auto-discovery** - Tự tìm tất cả endpoints

---

### Option 2: Dùng CẢ 2 (Hiện tại)

```yaml
spring:
  security:
    oauth2:
      resourceserver:
        jwt:
          issuer-uri: http://localhost:8765/realms/authentication-service
          jwk-set-uri: http://localhost:8765/realms/authentication-service/protocol/openid-connect/certs
```

**Khi nào dùng**:
- 🟡 Muốn **hardcode** jwks_uri để tránh discovery call
- 🟡 Keycloak discovery endpoint có vấn đề
- 🟡 Production environment cần **performance tối đa** (skip discovery)

**Nhược điểm**:
- ⚠️ Nếu Keycloak thay đổi certs URL → Phải update manual
- ⚠️ Nhiều config hơn

---

### Option 3: CHỈ dùng `jwk-set-uri` ❌ (KHÔNG khuyến nghị)

```yaml
spring:
  security:
    oauth2:
      resourceserver:
        jwt:
          jwk-set-uri: http://localhost:8765/realms/authentication-service/protocol/openid-connect/certs
          # KHÔNG có issuer-uri
```

**Vấn đề**:
- ❌ **KHÔNG validate `iss` claim** trong JWT
- ❌ Token từ realm khác vẫn được chấp nhận
- ❌ **Mất bảo mật** - Dễ bị token replay attack
- ❌ Không có auto-discovery

**⚠️ NGUY HIỂM - Không nên dùng!**

---

## Best Practices

### ✅ Khuyến nghị #1: Chỉ dùng `issuer-uri`

```yaml
spring:
  security:
    oauth2:
      resourceserver:
        jwt:
          issuer-uri: http://localhost:8765/realms/authentication-service
```

**Tại sao**:
- ✅ Đơn giản nhất
- ✅ Auto-discovery tất cả
- ✅ Linh hoạt khi Keycloak thay đổi

---

### ✅ Khuyến nghị #2: Environment-specific config

#### Development:
```yaml
# application-dev.yaml
spring:
  security:
    oauth2:
      resourceserver:
        jwt:
          issuer-uri: http://localhost:8765/realms/authentication-service
```

#### Production (Docker):
```yaml
# application-prod.yaml
spring:
  security:
    oauth2:
      resourceserver:
        jwt:
          issuer-uri: http://keycloak:8080/realms/authentication-service
```

---

### ✅ Khuyến nghị #3: Kiểm tra Discovery Document

**Test Discovery endpoint**:
```bash
curl http://localhost:8765/realms/authentication-service/.well-known/openid-configuration
```

**Kiểm tra**:
- ✅ `issuer` có đúng không?
- ✅ `jwks_uri` có hoạt động không?
- ✅ Các endpoints khác có đầy đủ không?

---

### ✅ Khuyến nghị #4: Monitor public key rotation

**Keycloak tự động rotate keys** (mặc định: 90 ngày)

```json
{
  "keys": [
    {
      "kid": "new-key-2024",  // Key mới
      "kty": "RSA",
      ...
    },
    {
      "kid": "old-key-2023",  // Key cũ (vẫn valid)
      "kty": "RSA",
      ...
    }
  ]
}
```

**Spring Boot xử lý tự động**:
- ✅ Cache cả 2 keys
- ✅ Verify bằng key phù hợp (theo kid)
- ✅ Tự động refresh cache khi cần

---

## Troubleshooting

### ❌ Error: "Unable to find key with kid"

**Nguyên nhân**: Keycloak đã rotate keys, Spring Boot cache chưa update

**Giải pháp**:
```bash
# Restart API Gateway để reload keys
docker-compose restart api-gateway
```

**Hoặc cấu hình auto-refresh**:
```yaml
spring:
  security:
    oauth2:
      resourceserver:
        jwt:
          issuer-uri: http://localhost:8765/realms/authentication-service
          jwk-set-cache-lifespan: 600s  # Refresh mỗi 10 phút
```

---

### ❌ Error: "Issuer does not match"

**Nguyên nhân**: JWT `iss` claim không khớp với `issuer-uri`

**Kiểm tra JWT**:
```bash
# Decode JWT tại https://jwt.io
# Check iss claim:
{
  "iss": "http://localhost:8765/realms/wrong-realm",  // ← Sai realm!
  ...
}
```

**Giải pháp**: Đảm bảo `issuer-uri` khớp CHÍNH XÁC với `iss` claim

```yaml
# Phải khớp 100%
spring:
  security:
    oauth2:
      resourceserver:
        jwt:
          issuer-uri: http://localhost:8765/realms/authentication-service
```

---

### ❌ Error: "Connection refused to localhost:8765"

**Nguyên nhân**: API Gateway chạy trong Docker, không thể connect localhost

**Giải pháp** (Production/Docker):
```yaml
# Dùng Docker service name thay vì localhost
spring:
  security:
    oauth2:
      resourceserver:
        jwt:
          issuer-uri: http://keycloak:8080/realms/authentication-service
```

---

## So sánh tổng hợp

| Tính năng | `issuer-uri` ONLY | `jwk-set-uri` ONLY | CẢ 2 |
|-----------|------------------|-------------------|------|
| **Validate iss claim** | ✅ | ❌ | ✅ |
| **Verify signature** | ✅ | ✅ | ✅ |
| **Auto-discovery** | ✅ | ❌ | ✅ |
| **Linh hoạt** | ✅ | ❌ | 🟡 |
| **Bảo mật** | ✅ | ❌ Thiếu | ✅ |
| **Đơn giản** | ✅ | 🟡 | ❌ |
| **Khuyến nghị** | ✅ **YES** | ❌ NO | 🟡 OK |

---

## Tóm tắt

### `jwk-set-uri`:
- 🔑 URL để **tải public keys** của Keycloak
- ✅ Verify **chữ ký JWT** (signature)
- 🎯 Đảm bảo token **không bị giả mạo**
- 📦 Public keys được **cache** (performance cao)

### `issuer-uri`:
- 🏷️ URL **gốc của Keycloak realm**
- ✅ Validate **`iss` claim** trong JWT
- 🎯 Đảm bảo token từ **đúng nguồn**
- 🔍 **Auto-discovery** tất cả endpoints
- 🛡️ Ngăn **token replay attack**

### Kết luận:

✅ **KHUYẾN NGHỊ**: Chỉ dùng `issuer-uri`

```yaml
spring:
  security:
    oauth2:
      resourceserver:
        jwt:
          issuer-uri: http://localhost:8765/realms/authentication-service
```

**Lý do**:
- ✅ Đơn giản nhất (1 dòng config)
- ✅ Auto-discovery tất cả (bao gồm jwks_uri)
- ✅ Linh hoạt khi Keycloak thay đổi
- ✅ Đầy đủ validation (iss + signature)

🎯 **Spring Boot tự động làm mọi thứ còn lại!**
