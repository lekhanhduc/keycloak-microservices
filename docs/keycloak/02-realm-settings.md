# ⚙️ Realm Settings

> Cấu hình Realm: Login, Sessions, Tokens, Default Roles

---

## 📋 Mục Lục

- [Login Configuration](#login-configuration)
- [Sessions vs Tokens](#sessions-vs-tokens)
- [Token Settings](#token-settings)
- [Default Roles](#default-roles)

---

## Login Configuration

**Realm Settings** = Cấu hình cách users đăng ký, đăng nhập, và quản lý tài khoản

**Truy cập**: Keycloak Admin Console → Realm settings → Tab "Login"

### Các cấu hình quan trọng:

| Setting | Mô tả | Khi nào bật | Khi nào tắt |
|---------|-------|-------------|-------------|
| **User registration** | Cho phép users tự đăng ký | Public app (E-commerce, SaaS) | Internal company app |
| **Forgot password** | Users tự reset password qua email | Hầu hết các app | Khi bảo mật cao |
| **Remember me** | Giữ login sau khi đóng browser | User-friendly apps | High-security systems |
| **Email as username** | Dùng email làm username | App hiện đại (đơn giản) | Gaming, forums (muốn username riêng) |
| **Login with email** | Login bằng email hoặc username | Tăng trải nghiệm user | Không cần thiết |
| **Duplicate emails** | Nhiều users dùng 1 email | Hiếm khi cần | Đa số trường hợp (bảo mật) |
| **Verify email** | Bắt buộc verify email | Public registration | Internal users |
| **Edit username** | Users tự đổi username | Hiếm khi cần | Đa số trường hợp |

### Cấu hình phổ biến:

**E-commerce / Public SaaS**:
```
✅ User registration: ON
✅ Forgot password: ON
✅ Remember me: ON
✅ Email as username: ON
✅ Verify email: ON
❌ Duplicate emails: OFF
❌ Edit username: OFF
```

**Internal Company App**:
```
❌ User registration: OFF (admin tạo account)
✅ Forgot password: ON
❌ Remember me: OFF (bảo mật)
❌ Email as username: OFF
❌ Verify email: OFF
❌ Duplicate emails: OFF
❌ Edit username: OFF
```

⚠️ **Lưu ý**: Nếu bật `Forgot password` hoặc `Verify email` → Phải cấu hình **SMTP server** ở tab "Email"!

---

## Sessions vs Tokens

**Sessions** và **Tokens KHÔNG phải lựa chọn** - Chúng **hoạt động cùng nhau**!

### So sánh:

| Tiêu chí | SESSIONS | TOKENS |
|----------|----------|--------|
| **Là gì** | Phiên làm việc của user trong Keycloak | JWT token gửi cho application |
| **Lưu ở đâu** | **Server-side** (Keycloak server) | **Client-side** (Browser, app) |
| **Mục đích** | Quản lý "user đang online", SSO | Authorization cho API calls |
| **Config ở** | Realm settings → **Sessions** | Realm settings → **Tokens** |
| **Timeout** | User phải LOGIN LẠI | Tự động refresh (KHÔNG cần login) |

### Luồng hoạt động:

```
User Login
    ↓
┌──────────────────────────────┐
Keycloak tạo CẢ 2:
├─ 1. Session (server-side)
│   ├─ SSO Session Idle: 30 min
│   └─ SSO Session Max: 8 hours
├─ 2. Tokens (client-side)
│   ├─ Access Token: 15 min
│   └─ Refresh Token: 1 hour
└──────────────────────────────┘

App dùng Tokens gọi API
    ↓
Backend decode Token (KHÔNG gọi Keycloak)
    ↓
Access Token hết hạn → Dùng Refresh Token
    ↓
Keycloak check Session:
    ├─ Session còn → Phát token mới ✅
    └─ Session hết → Phải login lại ❌
```

### Mối quan hệ phụ thuộc:

```
Session (Bố)
  ├─ Còn sống → Tokens có thể refresh
  ├─ Chết → Tokens KHÔNG refresh được
  └─ Logout → Session bị kill → Tokens vô hiệu

Tokens (Con)
  ├─ Access Token hết hạn → Dùng Refresh Token lấy mới
  ├─ Refresh Token hết hạn → Check Session
  │  ├─ Session còn → Extend Refresh Token
  │  └─ Session hết → Phải login lại
  └─ Token hợp lệ → Gọi API thành công
```

### Tăng thời gian user không bị logout:

| Mục tiêu | Điều chỉnh ở đâu | Setting nào |
|----------|-----------|-------------|
| User không logout khi idle | **Sessions** | ↑ SSO Session Idle |
| User làm việc cả ngày | **Sessions** | ↑ SSO Session Max |
| Giảm số lần refresh token | **Tokens** | ↑ Access Token Lifespan |
| App offline vẫn dùng được | **Tokens** | ↑ Access Token Lifespan |

### Cấu hình đề xuất:

**E-commerce / Public App**:
```
Sessions:
  ├─ SSO Session Idle: 30 minutes
  └─ SSO Session Max: 8 hours

Tokens:
  ├─ Access Token: 15 minutes
  └─ Refresh Token: 1 day
```

**Banking App (Bảo mật cao)**:
```
Sessions:
  ├─ SSO Session Idle: 5 minutes
  └─ SSO Session Max: 30 minutes

Tokens:
  ├─ Access Token: 5 minutes
  └─ Refresh Token: 10 minutes
```

**Internal Company App**:
```
Sessions:
  ├─ SSO Session Idle: 60 minutes
  └─ SSO Session Max: 12 hours

Tokens:
  ├─ Access Token: 30 minutes
  └─ Refresh Token: 2 hours
```

**Best Practice**: Session dài (giờ), Access Token ngắn (phút), Refresh Token trung bình (giờ/ngày)

---

## Token Settings

**Tokens settings** = Cấu hình chi tiết về JWT tokens, action tokens, và flows

**Truy cập**: Keycloak Admin Console → Realm settings → Tab "Tokens"

### Các settings quan trọng:

| Setting | Mặc định | Mô tả | Khuyến nghị |
|---------|---------|-------|-------------|
| **Access Token Lifespan** | 5 min | Token hết hạn sau 5 phút | Banking: 5 min, E-commerce: 15 min, Internal: 30 min |
| **Revoke Refresh Token** | OFF | Token dùng nhiều lần hay 1 lần? | Banking: ON (rotation), Others: OFF |
| **Client Login Timeout** | 1 min | Hoàn thành login flow trong 1 phút | 1-2 phút |
| **User-Initiated Action** | 5 min | Token cho forgot password, verify email | 5-10 min (user check email ngay) |
| **Admin-Initiated Action** | 12 hours | Token khi admin gửi email cho user | 12-24 hours (user có thể bận) |

### Revoke Refresh Token - Quan trọng!

**OFF (Mặc định)**: Refresh token dùng nhiều lần
```
Refresh Token A → Dùng lần 1 → Nhận Access Token
                → Dùng lần 2 → Nhận Access Token
                → Dùng lần 3... (cho đến khi hết hạn)
```

**ON (Token Rotation)**: Refresh token chỉ dùng 1 lần, sau đó bị revoke
```
Refresh Token A → Dùng 1 lần → Nhận Access Token + Refresh Token B
Refresh Token A → Bị revoke (không dùng được nữa)
Refresh Token B → Dùng 1 lần → Nhận Access Token + Refresh Token C
...
```

**Lợi ích khi ON**:
- ✅ Phát hiện token bị đánh cắp (attacker dùng old token → fail)
- ✅ Best practice for security

### Override Action Tokens:

Ghi đè thời gian cho từng action cụ thể:

```
Email Verification:      30 minutes (user có thể check email chậm)
Forgot Password:         30 minutes (user tìm email, click link)
Execute Actions:         60 minutes (admin force user update profile)
```

### Cấu hình đề xuất theo loại app:

**E-commerce / Public SaaS**:
```
Access Token:            15 minutes
Revoke Refresh Token:    OFF (dùng nhiều lần)
User-Initiated Action:   10 minutes
Admin-Initiated Action:  24 hours
Forgot Password:         30 minutes
```

**Banking / High Security**:
```
Access Token:            5 minutes
Revoke Refresh Token:    ON (rotation, an toàn hơn)
User-Initiated Action:   5 minutes
Admin-Initiated Action:  12 hours
Forgot Password:         10 minutes
```

**Internal Company App**:
```
Access Token:            30 minutes
Revoke Refresh Token:    OFF
User-Initiated Action:   30 minutes
Admin-Initiated Action:  24 hours
Forgot Password:         60 minutes
```

⚠️ **Lưu ý**: Access Token Lifespan nên **ngắn hơn** SSO Session Idle (VD: 15 min < 30 min)

---

## Default Roles

**Default Roles** = Roles được **TỰ ĐỘNG GÁN** cho users mới khi đăng ký hoặc được tạo

**Truy cập**: Keycloak Admin Console → Realm settings → User registration → Tab "Default roles"

### 4 Default Roles phổ biến:

| Role | Client | Chức năng | Nên giữ? |
|------|--------|-----------|----------|
| **view-profile** | account | User xem profile của mình | ✅ GIỮ |
| **manage-account** | account | User đổi password, update profile | ✅ GIỮ |
| **uma_authorization** | - | User-Managed Access (share resources) | ❌ XÓA (ít dùng) |
| **offline_access** | - | App lấy offline tokens (mobile) | 🤔 Tùy app |

### Chi tiết từng role:

**view-profile**:
```
Chức năng:
  ├─ User vào Account Console xem thông tin
  ├─ Xem email, username, first name, last name
  └─ KHÔNG được sửa (chỉ xem)

Nếu xóa:
  └─ ❌ User KHÔNG xem được profile → GIỮ LẠI
```

**manage-account**:
```
Chức năng:
  ├─ User tự đổi password
  ├─ Cập nhật profile (email, name)
  ├─ Enable/disable 2FA (OTP)
  ├─ Xem active sessions
  └─ Revoke sessions

Nếu xóa:
  └─ ❌ User KHÔNG tự quản lý account → Phải liên hệ admin → GIỮ LẠI
```

**uma_authorization**:
```
Chức năng:
  ├─ User-Managed Access (UMA)
  ├─ User share tài nguyên với người khác
  └─ Fine-grained authorization (advanced)

Nếu xóa:
  └─ ✅ Không ảnh hưởng (hầu hết app không dùng UMA) → CÓ THỂ XÓA
```

**offline_access**:
```
Chức năng:
  ├─ App lấy offline tokens (long-lived)
  ├─ Mobile app sync data khi user offline
  └─ Background services

Nếu xóa:
  ├─ ❌ Mobile app không dùng offline tokens
  └─ ❌ User phải login lại thường xuyên → XÓA nếu không có mobile app
```

### Cấu hình đề xuất:

**E-commerce / Public SaaS** (có mobile app):
```
✅ view-profile       (Users xem profile)
✅ manage-account     (Users tự quản lý)
❌ uma_authorization  (Không cần UMA)
✅ offline_access     (Mobile app cần)
```

**Internal Company App** (web only):
```
✅ view-profile       (Nhân viên xem profile)
✅ manage-account     (Nhân viên đổi password)
❌ uma_authorization  (Không cần)
❌ offline_access     (Web app, không cần)
```

**Banking / High Security**:
```
✅ view-profile       (Users xem profile)
❌ manage-account     (Admin quản lý, users KHÔNG tự đổi)
❌ uma_authorization  (Không cần)
❌ offline_access     (Bảo mật cao, không cho offline tokens)
```

**Khuyến nghị chung**: Giữ `view-profile` + `manage-account`, xóa `uma_authorization`, tùy chọn `offline_access`

---

[← Quay lại](./README.md) | [Tiếp theo: Client Configuration →](./03-clients.md)
