# 👥 User Management

> Hướng dẫn tạo và quản lý users trong Keycloak

---

## 📋 Mục Lục

- [Tạo Admin User](#tạo-admin-user)
- [Tạo Regular User](#tạo-regular-user)
- [Test Login](#test-login)
- [Self-Registration](#self-registration)

---

## Tạo Admin User

⚠️ **QUAN TRỌNG**: Tạo admin user vĩnh viễn TRƯỚC KHI xóa admin tạm thời!

### Bước 1: Thêm User Mới

1. Vào menu "Users" (sidebar bên trái)
2. Click "Add user" hoặc "Create new user"
3. Điền thông tin:
   ```
   Username:        lekhanhduc212
   Email:           duc@example.com
   First name:      Le Khanh
   Last name:       Duc
   Email verified:  ✅ ON
   Enabled:         ✅ ON
   ```
4. Click "Create"

---

### Bước 2: Đặt Password

1. Click vào tab "Credentials"
2. Click "Set password"
3. Điền thông tin:
   ```
   Password:              123456
   Password confirmation: 123456
   Temporary:             ❌ OFF  (Tắt để không phải đổi password lần đầu)
   ```
4. Click "Save" → Confirm "Save password"

---

### Bước 3: Gán Roles

⚠️ **QUAN TRỌNG**: Phải gán **2 loại roles** để có quyền quản trị Keycloak Admin Console!

#### A. Gán Realm Roles

**Mục đích**: Phân quyền cho ứng dụng của bạn

1. Click vào tab "Role mappings"
2. Click "Assign role"
3. Chọn **"Filter by realm roles"** (nếu cần)
4. Tick chọn roles:
   - ✅ **ADMIN** (quyền admin trong app)
   - ✅ **USER** (quyền user cơ bản)
5. Click "Assign"

#### B. Gán Client Roles (realm-management)

**Mục đích**: Quản trị Keycloak Admin Console

1. Vẫn ở tab "Role mappings"
2. Click "Assign role"
3. Click dropdown **"Filter by clients"**
4. Chọn client **"realm-management"**
5. Tick chọn role:
   - ✅ **realm-admin** (full admin access)
6. Click "Assign"

---

### Phân biệt 2 loại Roles:

| Tiêu chí | Realm Roles | Client Roles |
|----------|-------------|-------------|
| **Mục đích** | Phân quyền cho **ứng dụng của bạn** | Phân quyền cho **Keycloak Admin Console** |
| **Scope** | Toàn realm (global) | Chỉ cho 1 client |
| **Ví dụ** | USER, ADMIN, MANAGER | realm-admin, manage-users |
| **Trong JWT** | `realm_access.roles` | `resource_access.realm-management.roles` |

---

### Client đặc biệt: realm-management

**realm-management** = Client đại diện cho Keycloak Admin Console

**Các roles quan trọng**:

| Role Name | Quyền hạn | Khi nào dùng |
|-----------|-----------|-------------|
| **realm-admin** | Full access - Tất cả quyền | Admin user (BẮT BUỘC) |
| **manage-users** | Tạo, sửa, xóa users | User manager |
| **view-users** | Chỉ xem users | Support team |
| **manage-clients** | Tạo, sửa, xóa clients | DevOps team |
| **view-clients** | Chỉ xem clients | Auditor |

---

## Tạo Regular User

### Bước 1: Thêm User

```
Username:        john_doe
Email:           john@example.com
First name:      John
Last name:       Doe
Email verified:  ✅ ON
Enabled:         ✅ ON
```

### Bước 2: Đặt Password

```
Password:    123456
Temporary:   ❌ OFF
```

### Bước 3: Gán Roles

**CHỈ gán Realm Roles**:
- ✅ **USER** (quyền user cơ bản)
- ❌ KHÔNG gán Client Roles (không cần vào Admin Console)

---

## Test Login

### Test trên Keycloak Account Console:

1. Mở browser mới (incognito)
2. Vào: `http://localhost:8765/realms/microservices-realm/account`
3. Login với:
   ```
   Username: lekhanhduc212
   Password: 123456
   ```
4. ✅ Nếu thành công → Thấy Account Console

### Test Admin Console:

1. Vào: `http://localhost:8765/admin/microservices-realm/console`
2. Login với admin user
3. ✅ Nếu có role `realm-admin` → Thấy Admin Console

---

## Self-Registration

**Cho phép users tự đăng ký** (không cần admin tạo)

### Bước 1: Bật User Registration

```
Realm settings → Tab "Login"
→ User registration: ON
→ Save
```

### Bước 2: User tự đăng ký

```
1. User vào trang login Keycloak
2. Click link "Register" / "Sign up"
3. Điền form đăng ký:
   - Username
   - Email
   - First name
   - Last name
   - Password
4. Click "Register"
5. Keycloak tự động tạo user
6. User có thể login ngay
```

### Bước 3: Tùy chọn - Verify Email

```
Realm settings → Tab "Login"
→ Verify email: ON
→ Save

→ User phải verify email trước khi login
→ Cần config SMTP server (tab "Email")
```

---

## Luồng Tạo User

### Admin tạo user:

```
Frontend Admin Panel
  ↓
POST /api/admin/users (Backend API)
  ↓
Backend gọi Keycloak Admin API
  ↓
Keycloak tạo user
  ↓
Backend lưu vào DB (optional - nếu cần business data)
```

### User tự đăng ký:

```
Frontend
  ↓
Redirect đến Keycloak registration page
  ↓
User điền form → Keycloak tạo user
  ↓
User login lần đầu
  ↓
Backend tự động sync vào DB (optional)
```

---

## Lưu User Ở Đâu?

### Chiến lược 1: CHỈ lưu ở Keycloak
```
✅ Đơn giản - Không duplicate data
✅ Single Source of Truth
❌ Không lưu thông tin business (address, phone)
```

### Chiến lược 2: Keycloak + Your Database
```
Keycloak: username, email, password, roles
Your DB:  keycloak_id, avatar, phone, address, orders...

✅ Lưu thêm business data
✅ Có relations (orders, cart)
❌ Phức tạp hơn - Phải sync
```

---

[← Quay lại](./README.md) | [Tiếp theo: Roles & Groups →](./05-roles-groups.md)
