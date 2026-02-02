# 🎓 Kiến Thức Cơ Bản về Keycloak

> Các khái niệm nền tảng cần hiểu trước khi sử dụng Keycloak

---

## 📋 Mục Lục

- [Realm là gì?](#realm-là-gì)
- [Client là gì?](#client-là-gì)
- [Roles là gì?](#roles-là-gì)
- [Users là gì?](#users-là-gì)
- [Roles vs Groups](#roles-vs-groups)
- [Tóm tắt mối quan hệ](#tóm-tắt-mối-quan-hệ)

---

## Realm là gì?

**Realm** = **Không gian cô lập** (giống như **Database** trong SQL)

### Đặc điểm:
- Mỗi realm chứa: Users, Clients, Roles, Groups riêng biệt
- Data giữa các realms **hoàn toàn tách biệt**
- Mỗi realm có cấu hình riêng: login theme, token settings, email config

### So sánh:

| Keycloak | Database | Multi-tenant |
|----------|----------|-------------|
| **Realm** | **Database** | **Tenant** |
| Users | Tables/Rows | Customers |
| Clients | Applications | Apps per tenant |
| Roles | Permissions | Roles per tenant |

### Ví dụ:

```
Keycloak Server
├── Realm: master (quản lý Keycloak)
│   └── Users: admin (super admin)
├── Realm: microservices-realm (ứng dụng của bạn)
│   ├── Users: customer1, manager1, admin
│   ├── Clients: microservices-client, mobile-app
│   └── Roles: USER, ADMIN, MANAGER
└── Realm: another-app
    └── Users: user1, user2
```

### Quy tắc quan trọng:
- ❌ **KHÔNG** dùng `master` realm cho ứng dụng
- ✅ **LUÔN** tạo realm riêng cho mỗi ứng dụng/dự án

---

## Client là gì?

**Client** = **Ứng dụng** cần authentication (đại diện cho 1 application)

### Đặc điểm:
- Client = Frontend app, Backend service, Mobile app, hoặc bất kỳ ứng dụng nào cần login
- Mỗi client có **Client ID** (unique identifier) và **Client Secret** (password)
- Client có cấu hình riêng: redirect URIs, token settings, authentication flows

### Ví dụ:

```
Realm: microservices-realm
├── Client: microservices-client (Backend service)
│   ├── Client ID: microservices-client
│   ├── Client Secret: a1b2c3d4-e5f6-7890-abcd
│   └── Type: Confidential (có secret)
├── Client: react-frontend (Frontend SPA)
│   ├── Client ID: react-app
│   ├── Client Secret: (không có)
│   └── Type: Public (không có secret)
└── Client: mobile-app (Mobile app)
    ├── Client ID: mobile-app
    └── Type: Public
```

### Loại Client:

| Type | Mô tả | Có Secret? | Ví dụ |
|------|-------|-----------|-------|
| **Confidential** | Backend services, server-side apps | ✅ Có | Spring Boot API, Node.js server |
| **Public** | Frontend apps, mobile apps | ❌ Không | React SPA, Mobile app |

---

## Roles là gì?

**Roles** = **Quyền hạn** của users (permissions)

### Có 2 loại Roles:

#### 1. **Realm Roles** (Global roles)

- **Mục đích**: Phân quyền cho **ứng dụng của bạn** (backend services)
- **Scope**: Toàn bộ realm (áp dụng cho tất cả clients)
- **Ví dụ**: USER, ADMIN, MANAGER, EMPLOYEE
- **Dùng trong code**:
  ```java
  @PreAuthorize("hasAuthority('ADMIN')")
  public void deleteUser() { ... }
  ```
- **Trong JWT token**:
  ```json
  {
    "realm_access": {
      "roles": ["USER", "ADMIN"]
    }
  }
  ```

#### 2. **Client Roles** (Roles cho client cụ thể)

- **Mục đích**: Phân quyền cho **client cụ thể** (như Keycloak Admin Console)
- **Scope**: Chỉ cho 1 client (vd: `realm-management`)
- **Ví dụ**: realm-admin, manage-users, view-clients
- **Dùng để**: Quản trị Keycloak (tạo user, client, config realm)
- **Trong JWT token**:
  ```json
  {
    "resource_access": {
      "realm-management": {
        "roles": ["realm-admin", "manage-users"]
      }
    }
  }
  ```

### So sánh:

| Tiêu chí | Realm Roles | Client Roles |
|----------|-------------|-------------|
| **Mục đích** | Phân quyền cho app của bạn | Phân quyền cho Keycloak Admin Console |
| **Scope** | Toàn realm (global) | Chỉ cho 1 client |
| **Ví dụ** | USER, ADMIN, MANAGER | realm-admin, manage-users |
| **Khi nào dùng** | Backend cần check quyền | Cần quản trị Keycloak |

### Client đặc biệt: `realm-management`

- **`realm-management`** = Client đại diện cho **Keycloak Admin Console**
- Roles của client này = Quyền quản trị Keycloak:
  - **realm-admin**: Full admin access (BẮT BUỘC cho admin user)
  - **manage-users**: Tạo, sửa, xóa users
  - **manage-clients**: Tạo, sửa, xóa clients
  - **manage-realm**: Cấu hình realm settings
  - **view-users**: Chỉ xem users (read-only)

---

## Users là gì?

**Users** = **Tài khoản người dùng** trong hệ thống

### Đặc điểm:
- Mỗi user có: username, email, password, first name, last name
- User được gán **roles** để có quyền hạn
- User có thể join **groups** (tổ chức theo team)

### Phân loại Users:

#### 1. **Admin User** (Quản trị viên)

**Cần có**:
- **Realm Roles**: ADMIN, USER (cho ứng dụng)
- **Client Roles** (realm-management): realm-admin (cho Keycloak Admin Console)

**Có thể làm gì**:
- ✅ Quản trị Keycloak (tạo user, client, role)
- ✅ Có quyền ADMIN trong ứng dụng

#### 2. **Regular User** (Người dùng thường)

**Cần có**:
- **Realm Roles**: USER (chỉ cho ứng dụng)
- **Client Roles**: KHÔNG CẦN

**Có thể làm gì**:
- ✅ Dùng ứng dụng với quyền USER
- ❌ KHÔNG vào được Keycloak Admin Console

---

## Roles vs Groups

### So sánh:

| Tiêu chí | ROLES | GROUPS |
|----------|-------|--------|
| **Là gì** | Quyền hạn (What can you **DO**?) | Tổ chức users (Who are **YOU**?) |
| **Mục đích** | Phân quyền chức năng | Tổ chức theo team/department |
| **Ví dụ** | ADMIN, USER, EDITOR, VIEWER | IT_TEAM, HR_DEPARTMENT, DEVELOPERS |
| **Dùng trong code** | ✅ Check authorization | ❌ Không check trực tiếp |
| **Assign** | Gán trực tiếp cho user | User join group → Nhận roles của group |

### Tại sao cần cả 2?

**Chỉ dùng ROLES** (❌ Khó quản lý):
```
Công ty có 100 developers, mỗi người cần 5 roles
→ Phải gán: 100 users × 5 roles = 500 lần assign! 😫
→ Developer mới join → Gán lại 5 roles
→ Thêm role mới → Gán cho 100 users
```

**Dùng GROUPS + ROLES** (✅ Dễ quản lý):
```
Bước 1: Tạo group "Developers" và gán 5 roles cho group
Bước 2: Users join group "Developers"
→ Tự động nhận tất cả 5 roles! 🎉
→ Developer mới → Chỉ cần join group (1 action)
→ Thêm role → Gán cho group (tất cả users nhận luôn)
```

### Ví dụ thực tế:

```
Group: Senior Developers
  ├─ Roles: USER, DEVELOPER, CODE_REVIEWER, DEPLOYMENT_ACCESS
  ├─ Users:
  │   ├─ john@company.com (→ tự động có 4 roles)
  │   └─ jane@company.com (→ tự động có 4 roles)

Group: Junior Developers
  ├─ Roles: USER, DEVELOPER, CODE_ACCESS
  └─ Users:
      ├─ intern1@company.com (→ tự động có 3 roles)
      └─ intern2@company.com (→ tự động có 3 roles)
```

**Backend code vẫn check ROLES**, không quan tâm GROUP:
```java
@DeleteMapping("/admin")
@PreAuthorize("hasAuthority('ADMIN')")  // ← Check ROLE, không phải GROUP
public void deleteUser() { ... }
```

**Kết luận**:
- 🔑 **ROLES** = Quyền làm gì (permissions)
- 👥 **GROUPS** = Thuộc nhóm nào (organization)
- ✅ **Dùng cả 2** = Quản lý hiệu quả, dễ scale!

---

## Tóm tắt mối quan hệ

```
Keycloak Server
└── Realm: microservices-realm (Database)
    ├── Users (Tài khoản)
    │   ├── admin@example.com
    │   │   ├── Realm Roles: ADMIN, USER
    │   │   └── Client Roles (realm-management): realm-admin
    │   └── user@example.com
    │       └── Realm Roles: USER
    ├── Clients (Ứng dụng)
    │   ├── microservices-client (Backend API)
    │   ├── react-frontend (Frontend SPA)
    │   └── realm-management (Keycloak Admin Console)
    └── Roles (Quyền hạn)
        ├── Realm Roles: USER, ADMIN, MANAGER
        └── Client Roles (realm-management): realm-admin, manage-users
```

---

## 🔑 Kiến thức quan trọng cần nhớ

1. **Realm** = Database (mỗi app nên có realm riêng)
2. **Client** = Application cần authentication
3. **Realm Roles** = Quyền trong app của bạn (USER, ADMIN)
4. **Client Roles** = Quyền cho Keycloak Admin Console (realm-admin)
5. **Admin User** = Cần CẢ 2 loại roles (Realm + Client)
6. **Regular User** = Chỉ cần Realm roles

---

[← Quay lại](./README.md) | [Tiếp theo: Realm Settings →](./02-realm-settings.md)
