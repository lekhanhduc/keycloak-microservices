# 🔐 Keycloak Integration Documentation

> Tài liệu tích hợp Keycloak cho hệ thống Microservices Spring Boot + Next.js

---

## 📋 Mục Lục

### 1. [Kiến Thức Cơ Bản](./01-concepts.md)
- Realm là gì?
- Client là gì?
- Roles là gì?
- Users là gì?
- Realm-management client
- Roles vs Groups

### 2. [Realm Settings](./02-realm-settings.md)
- Login Configuration
- Sessions vs Tokens
- Token Settings
- Default Roles

### 3. [Client Configuration](./03-clients.md)
- Client là gì và khi nào tạo
- Các loại Client (Public, Confidential, Bearer-only)
- Capability Config (Authentication Flows)
- Login Settings (Redirect URIs, Web Origins)
- 3 Flows đặc biệt (Token Exchange, Device Grant, CIBA)

### 4. [User Management](./04-user-management.md)
- Tạo Admin User (Permanent)
- Tạo Regular User
- Gán Roles
- Test Login
- Self-Registration

### 5. [Roles & Groups](./05-roles-groups.md)
- Realm Roles vs Client Roles
- Groups là gì
- Roles vs Groups
- Best Practices

### 6. [OpenID Connect APIs](./06-openid-apis.md)
- Discovery Endpoint (`.well-known/openid-configuration`)
- Core Endpoints Overview
- **`issuer`** - Token issuer identifier
- **`authorization_endpoint`** - Login page URL  
- **`token_endpoint`** - Exchange code for tokens
- **`introspection_endpoint`** - Validate tokens
- **`userinfo_endpoint`** - Get user profile
- **`end_session_endpoint`** - Logout endpoint
- **`jwks_uri`** - Public keys for JWT verification
- **`check_session_iframe`** - Session status monitoring
- Frontchannel logout
- Advanced Features (Device Flow, CIBA, PAR)

### 7. [API Gateway Integration](./07-api-gateway-integration.md)
- Migration from authentication-service to Keycloak
- OAuth2 Resource Server configuration
- JWT validation with public keys
- Testing and troubleshooting
- Environment-specific configuration

### 8. [Security Approaches: GlobalFilter vs SecurityWebFilterChain](./08-security-approaches.md)
- Comparison of two security approaches
- GlobalFilter (Manual) vs SecurityWebFilterChain (Standard)
- Current implementation with SecurityWebFilterChain
- Role extraction and user info headers
- When to use each approach
- Migration guide

### 9. [JWT Validation: jwk-set-uri vs issuer-uri](./09-jwk-issuer-uri.md)
- Hiểu rõ về `jwk-set-uri` và `issuer-uri`
- `jwk-set-uri` - Public Keys để verify chữ ký JWT
- `issuer-uri` - Token Issuer validation và auto-discovery
- Mối quan hệ giữa 2 thuộc tính
- Có thể chỉ dùng 1 không?
- Best Practices và Troubleshooting

---

## 🚀 Quick Start

### Tạo Client cho Next.js:
```
Client ID: web-app
Client authentication: OFF
Flows: ✅ Standard flow only
Valid redirect URIs: http://localhost:3000/*
Web origins: http://localhost:3000
```

### Tạo Admin User:
```
1. Users → Add user
2. Set username, email
3. Credentials → Set password
4. Role mappings:
   - Realm roles: ADMIN, USER
   - Client roles (realm-management): realm-admin
```

---

## 📌 Cấu Hình Khuyến Nghị

### Next.js + Spring Boot Microservices:

**Clients cần tạo**:
- `web-app` (Next.js - Public)
- `postman-client` (Testing - Public)
- `backend-admin-client` (Backend M2M - Confidential)

**Realm Settings**:
- Access Token: 15 minutes
- SSO Session Idle: 30 minutes
- User registration: ON (nếu cho phép tự đăng ký)

**Default Roles**:
- ✅ view-profile
- ✅ manage-account
- ❌ uma_authorization (xóa)
- ❌ offline_access (xóa nếu không có mobile)

---

## 🔗 Links

- [Keycloak Official Docs](https://www.keycloak.org/documentation)
- [Next.js + Keycloak với NextAuth](https://next-auth.js.org/providers/keycloak)
- [Spring Security OAuth2 Resource Server](https://docs.spring.io/spring-security/reference/servlet/oauth2/resource-server/index.html)

---

## 📝 Ghi Chú

- README này được tách nhỏ để dễ tìm kiếm và quản lý
- Mỗi file tập trung vào 1 chủ đề cụ thể
- Cập nhật: 2025-01-27
