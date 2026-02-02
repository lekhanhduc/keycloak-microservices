# 🔑 Client Configuration

> Client = Application cần authentication/authorization từ Keycloak

---

## 📋 Mục Lục

- [Client là gì?](#client-là-gì)
- [Khi nào tạo Client?](#khi-nào-tạo-client)
- [Các loại Client](#các-loại-client)
- [Capability Config](#capability-config)
- [Login Settings](#login-settings)
- [3 Flows Đặc Biệt](#3-flows-đặc-biệt)

---

## Client là gì?

**Client** = Ứng dụng cần login/tokens từ Keycloak

### Ví dụ:
```
├─ Next.js frontend → 1 client
├─ Mobile app      → 1 client
├─ Admin panel     → 1 client
└─ Postman         → 1 client
```

### Nguyên tắc:
**1 app cần login = 1 client trong Keycloak**

---

## Khi nào tạo Client?

### ✅ CẦN tạo client:
- Frontend apps (Next.js, React, Mobile)
- Admin panels
- Testing tools (Postman)
- Backend cần gọi Keycloak Admin API

### ❌ KHÔNG cần client:
- Microservices CHỈ verify tokens (dùng Resource Server)
- Internal services không cần authentication

---

## Các loại Client

| Loại | Client Authentication | Ví dụ | Khi nào dùng |
|------|----------------------|-------|-------------|
| **Public** | OFF | Next.js, React, Mobile app | Frontend, SPAs, apps chạy trên browser/mobile |
| **Confidential** | ON | Backend services | Server-side apps, có thể giữ secret |
| **Bearer-only** | - | Microservices | Resource servers, CHỈ verify tokens |

---

## Capability Config

### 1. Client Authentication

| Setting | Loại Client | Khi nào dùng |
|---------|-------------|-------------|
| **OFF** | Public (không có secret) | Next.js, React, Mobile app |
| **ON** | Confidential (có secret) | Backend services |

---

### 2. Authorization

| Setting | Chức năng | Khi nào dùng |
|---------|-----------|-------------|
| **OFF** | Không fine-grained authz | Hầu hết apps |
| **ON** | UMA - User share resources | Apps như Google Drive |

---

### 3. Authentication Flow (Quan trọng!)

| Flow | Mô tả | Bật? | Use Case |
|------|-------|------|----------|
| **Standard flow** | Authorization Code (chuẩn OAuth2) | ✅ BẬT | Next.js, React, Mobile app |
| **Direct access grants** | Gửi username/password trực tiếp | ❌ TẮT | ⚠️ Chỉ testing/Postman |
| **Implicit flow** | Token trong URL (deprecated) | ❌ KHÔNG BAO GIỜ | ❌ Deprecated |
| **Service accounts roles** | M2M (Client Credentials) | Backend service | Backend gọi Admin API |
| **Standard Token Exchange** | Đổi token sang token khác | ❌ TẮT | Multi-realm (hiếm) |
| **OAuth 2.0 Device Grant** | Smart TV, IoT | ❌ TẮT | Smart TV, CLI tools |
| **OIDC CIBA Grant** | Push notification approve | ❌ TẮT | Banking (hiếm) |

---

### Cấu hình đề xuất:

#### **Next.js / React (Public Web)**:
```
Client authentication: OFF
Authorization: OFF
Flows:
  ✅ Standard flow
  ❌ Tất cả flows khác
```

#### **Mobile App**:
```
Client authentication: OFF
Authorization: OFF
Flows:
  ✅ Standard flow (PKCE tự động)
  ❌ Tất cả flows khác
```

#### **Backend Service** (gọi Keycloak Admin API):
```
Client authentication: ON
Authorization: OFF
Flows:
  ✅ Service accounts roles
  ❌ Tất cả flows khác
```

#### **Postman** (Testing):
```
Client authentication: OFF
Authorization: OFF
Flows:
  ✅ Standard flow (khuyến nghị)
  ✅ Direct access grants (test nhanh)
  ❌ Tất cả flows khác
```

⚠️ **Lưu ý**: 
- **Direct access grants**: Chỉ dùng testing, KHÔNG production
- **Implicit flow**: Deprecated, KHÔNG BAO GIỜ dùng
- **Service accounts**: Chỉ cho M2M (machine-to-machine)

---

## Login Settings

### 1. Root URL

**Là gì**: URL gốc của application

**Dùng để**: Keycloak tự động thêm vào các relative URLs

**Cấu hình**:
```
Next.js (dev):  http://localhost:3000
Next.js (prod): https://yourapp.com
Để trống:       Nếu muốn dùng absolute URLs
```

---

### 2. Home URL

**Là gì**: Trang chủ của app sau khi login thành công

**Dùng để**: 
- Keycloak redirect về đây sau logout
- Link "Back to application" trong Account Console

**Cấu hình**:
```
Next.js: http://localhost:3000/dashboard
Để trống: Không redirect sau logout
```

---

### 3. Valid Redirect URIs ⭐ (QUAN TRỌNG!)

**Là gì**: Danh sách URLs mà Keycloak ĐƯỢC PHÉP redirect user về sau khi login

**Luồng**:
```
1. User login Keycloak
2. Keycloak validate credentials ✅
3. Keycloak redirect về: http://localhost:3000/api/auth/callback
4. Keycloak CHECK: URL này có trong "Valid redirect URIs"?
   ├─ Có → ✅ Redirect
   └─ Không → ❌ Error: "Invalid redirect_uri"
```

**Cấu hình**:

```
Next.js với NextAuth:
  http://localhost:3000/*
  http://localhost:3000/api/auth/callback/keycloak

Next.js production:
  https://yourapp.com/*
  https://yourapp.com/api/auth/callback/keycloak

Wildcard:
  http://localhost:3000/*   ← Cho phép TẤT CẢ paths
  http://localhost:*/*      ← Cho phép TẤT CẢ ports (dev)
```

⚠️ **Lưu ý**:
```
✅ Dev: Có thể dùng wildcard (*)
❌ Production: NÊN cụ thể (bảo mật)
```

**Ví dụ**:
```
User click "Login" trên Next.js (localhost:3000)
  ↓
Browser chuyển sang Keycloak login page
  ↓
User nhập username/password
  ↓
Keycloak muốn chuyển user VỀ Next.js
  ↓
Keycloak CHECK: "Tôi có được phép chuyển user về 
                 http://localhost:3000/api/auth/callback không?"
  ↓
CHECK trong "Valid Redirect URIs"
  ├─ ✅ Nếu CÓ → Chuyển về
  └─ ❌ Nếu KHÔNG → Error: "Invalid redirect_uri"
```

---

### 4. Valid Post Logout Redirect URIs

**Là gì**: URLs được phép redirect về sau khi LOGOUT

**Luồng**:
```
User click "Logout"
  ↓
Frontend gọi Keycloak logout endpoint
  + Kèm redirect_uri: http://localhost:3000
  ↓
Keycloak CHECK: URL này có trong "Valid post logout redirect URIs"?
  ├─ Có → Logout + Redirect về http://localhost:3000
  └─ Không → Logout nhưng KHÔNG redirect
```

**Cấu hình**:
```
http://localhost:3000
http://localhost:3000/*
https://yourapp.com/*
```

---

### 5. Web Origins ⭐ (QUAN TRỌNG!)

**Là gì**: CORS configuration - Origins (FRONTEND) được phép gọi Keycloak APIs

**QUAN TRỌNG**: **Web Origins = FRONTEND Origins (KHÔNG phải Backend!)**

**Tại sao?**
```
Web Origins dùng cho CORS (Cross-Origin Resource Sharing)
→ CORS chỉ apply cho BROWSER (Frontend)
→ Backend KHÔNG bị CORS (gọi trực tiếp)
```

**Luồng**:
```
Next.js (browser) chạy ở http://localhost:3000

Browser muốn gọi Keycloak:
  fetch("http://localhost:8765/.../token")
  
Browser CHECK CORS:
  "Origin http://localhost:3000 có được phép gọi 
   http://localhost:8765 không?"
  
Keycloak CHECK:
  "http://localhost:3000 có trong Web Origins không?"
  
  ├─ ✅ Có → Cho phép
  └─ ❌ Không → CORS Error
```

**Cấu hình**:

```
Development:
  http://localhost:3000
  http://localhost:3001 (nếu có admin panel)

Production:
  https://yourapp.com
  https://admin.yourapp.com

Wildcard:
  *  ← Cho phép TẤT CẢ origins (CHỈ dev)
  +  ← Auto-detect từ Valid Redirect URIs (khuyến nghị)
```

⚠️ **Lưu ý**:
```
✅ Dev: Có thể dùng * hoặc +
❌ Production: Phải cụ thể (bảo mật CORS)
```

**Ví dụ so sánh FE vs BE**:
```
┌─────────────────────────────────────────┐
│ Next.js Frontend (localhost:3000)      │ ← Web Origins cần config
│   Browser gọi Keycloak                 │ ← CORS apply
└─────────────────────────────────────────┘
         ↓ CORS check
┌─────────────────────────────────────────┐
│ Keycloak (localhost:8765)              │
│ CHECK: localhost:3000 có trong         │
│        Web Origins không?              │
└─────────────────────────────────────────┘


┌─────────────────────────────────────────┐
│ Spring Boot Backend (localhost:8888)   │ ← KHÔNG cần Web Origins
│   Server gọi Keycloak                  │ ← KHÔNG có CORS
└─────────────────────────────────────────┘
         ↓ Direct server call (no CORS)
┌─────────────────────────────────────────┐
│ Keycloak (localhost:8765)              │
│ KHÔNG check CORS (server-to-server)   │
└─────────────────────────────────────────┘
```

---

## So Sánh Valid Redirect URIs vs Web Origins

| | Valid Redirect URIs | Web Origins |
|---|---------------------|-------------|
| **Là gì** | URLs Keycloak CHUYỂN user về | Domains được phép GỌI Keycloak |
| **Khi nào dùng** | SAU KHI login | KHI gọi Keycloak APIs |
| **Ví dụ** | `http://localhost:3000/callback` | `http://localhost:3000` |
| **Lỗi nếu thiếu** | "Invalid redirect_uri" | CORS Error |
| **Là FE hay BE** | URLs FE | **ORIGINS FE** ✅ |

**Tóm tắt**:
```
Valid Redirect URIs:
  = URLs Keycloak CHUYỂN user về
  = http://localhost:3000/callback
  
Web Origins:
  = Frontend domains được phép GỌI Keycloak
  = http://localhost:3000
  = CHỈ FE (không phải BE!)
```

---

## Lỗi Thường Gặp

### 1. "Invalid redirect_uri"

```
Nguyên nhân:
  URL callback KHÔNG có trong Valid Redirect URIs

Fix:
  Thêm URL vào Valid Redirect URIs:
  http://localhost:3000/api/auth/callback/keycloak
```

### 2. CORS Error

```
Nguyên nhân:
  Origin KHÔNG có trong Web Origins

Fix:
  Thêm origin vào Web Origins:
  http://localhost:3000
  
  Hoặc dùng: + (auto-detect)
```

### 3. Logout không redirect

```
Nguyên nhân:
  URL KHÔNG có trong Valid Post Logout Redirect URIs

Fix:
  Thêm URL vào Valid Post Logout Redirect URIs:
  http://localhost:3000/*
```

---

## Template Cấu Hình

### Next.js Development:
```
Client ID: web-app
Client authentication: OFF

Valid redirect URIs:
  http://localhost:3000/*

Valid post logout redirect URIs:
  http://localhost:3000/*

Web origins:
  +
```

### Next.js Production:
```
Client ID: web-app
Client authentication: OFF

Valid redirect URIs:
  https://yourapp.com/api/auth/callback/keycloak

Valid post logout redirect URIs:
  https://yourapp.com

Web origins:
  https://yourapp.com
```

### Backend Service:
```
Client ID: backend-admin-client
Client authentication: ON
Service accounts roles: ON

Valid redirect URIs:
  (để trống - backend không cần redirect user)

Web origins:
  (để trống - backend KHÔNG có CORS)
```

---

## 3 Flows Đặc Biệt

Các flows này dành cho use cases ĐẶC BIỆT, web app thường KHÔNG CẦN:

### 1. Standard Token Exchange

**Là gì**: Đổi token này sang token khác (cross-realm)

**Use case**:
```
Company có nhiều realms:
├─ internal-realm (nhân viên)
└─ partner-realm (đối tác)

Nhân viên login internal → Token A
→ Cần access partner app → Exchange token A → token B
→ KHÔNG login lại
```

**Khi nào bật**:
- ✅ Multi-realm systems
- ✅ SSO across different realms
- ❌ TẮT nếu chỉ có 1 realm

---

### 2. OAuth 2.0 Device Authorization Grant

**Là gì**: Login cho devices KHÔNG CÓ BROWSER

**Luồng**:
```
Smart TV hiển thị:
  "Vào http://login.example.com và nhập code: ABC-123"
    ↓
User mở phone, nhập code, login
    ↓
TV nhận token → Login thành công
```

**Khi nào bật**:
- ✅ Smart TV apps (Netflix, YouTube)
- ✅ CLI tools (kubectl, aws-cli)
- ✅ IoT devices
- ❌ TẮT nếu chỉ có web/mobile app

---

### 3. OIDC CIBA Grant

**Là gì**: Backend PUSH notification cho user approve (decoupled auth)

**Luồng**:
```
User vào ATM (không nhập PIN)
    ↓
ATM gửi request → Bank server
    ↓
Bank PUSH notification → Mobile app
    ↓
User approve trên phone
    ↓
ATM nhận token → Withdraw thành công
```

**Khi nào bật**:
- ✅ Banking (ATM approve bằng phone)
- ✅ High-security systems
- ✅ Passwordless authentication
- ❌ TẮT nếu web app thường

---

### So sánh:

| Flow | Use Case | Ví Dụ | Web App Thường |
|------|----------|-------|----------------|
| **Token Exchange** | Multi-realm | Company nhiều realms | ❌ TẮT |
| **Device Grant** | No-browser devices | Smart TV, CLI | ❌ TẮT |
| **CIBA Grant** | Push approve | Banking ATM | ❌ TẮT |

**Kết luận**: Hệ thống web/mobile thường CHỈ CẦN **Standard flow**!

---

## Client vs Resource Server

| | Client | Resource Server |
|---|--------|------------------|
| **Mục đích** | LOGIN users, NHẬN tokens | VERIFY tokens |
| **Ví dụ** | Next.js, Mobile app | user-service, product-service |
| **Tạo trong Keycloak?** | ✅ CẦN | ❌ KHÔNG (chỉ config code) |
| **Client secret?** | Public: NO, Confidential: YES | NO |

---

## Hệ Thống Nên Có

### Clients (tạo trong Keycloak):
```
├─ web-app (Next.js - Public)
├─ admin-panel (React - Public)
├─ mobile-app (Public)
└─ postman-client (Public - testing)
```

### Resource Servers (KHÔNG tạo client):
```
├─ user-service
├─ product-service
└─ order-service

→ Config OAuth2 Resource Server trong code
```

---

[← Quay lại](./README.md) | [Tiếp theo: User Management →](./04-user-management.md)
