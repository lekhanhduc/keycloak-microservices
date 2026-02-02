# 🎭 Roles & Groups

> Phân quyền và tổ chức users

---

## 📋 Mục Lục

- [Roles là gì?](#roles-là-gì)
- [Groups là gì?](#groups-là-gì)
- [Roles vs Groups](#roles-vs-groups)
- [Best Practices](#best-practices)

---

## Roles là gì?

**Roles** = **Quyền hạn** của users (What can you **DO**?)

### Realm Roles vs Client Roles

| Tiêu chí | Realm Roles | Client Roles |
|----------|-------------|-------------|
| **Mục đích** | Phân quyền cho app của bạn | Phân quyền cho Keycloak Admin Console |
| **Scope** | Toàn realm (global) | Chỉ cho 1 client |
| **Ví dụ** | USER, ADMIN, MANAGER | realm-admin, manage-users |
| **Khi nào dùng** | Backend cần check quyền | Cần quản trị Keycloak |

### Ví dụ Backend Code:

```java
// Check Realm Roles
@DeleteMapping("/users/{id}")
@PreAuthorize("hasAuthority('ADMIN')")
public void deleteUser(@PathVariable String id) {
    userService.delete(id);
}

@PostMapping("/posts")
@PreAuthorize("hasAnyAuthority('USER', 'ADMIN')")
public Post createPost(@RequestBody PostRequest request) {
    return postService.create(request);
}
```

### JWT Token Structure:

```json
{
  "realm_access": {
    "roles": ["USER", "ADMIN"]
  },
  "resource_access": {
    "realm-management": {
      "roles": ["realm-admin", "manage-users"]
    }
  }
}
```

---

## Groups là gì?

**Groups** = **Tổ chức users** theo team/department (Who are **YOU**?)

### Đặc điểm:

- Nhóm users theo cấu trúc tổ chức
- Groups có thể chứa sub-groups (phân cấp)
- Users join group → Tự động nhận roles của group
- KHÔNG check groups trong code (chỉ check roles)

### Ví dụ:

```
Company
├── IT Department
│   ├── Developers
│   │   ├── john@company.com
│   │   └── jane@company.com
│   └── DevOps
│       └── bob@company.com
└── HR Department
    └── hr1@company.com
```

---

## Roles vs Groups

### So sánh:

| Tiêu chí | ROLES | GROUPS |
|----------|-------|--------|
| **Là gì** | Quyền hạn (permissions) | Tổ chức users (organization) |
| **Mục đích** | Phân quyền chức năng | Tổ chức theo team/department |
| **Ví dụ** | ADMIN, USER, EDITOR, VIEWER | IT_TEAM, HR_DEPARTMENT, DEVELOPERS |
| **Dùng trong code** | ✅ Check authorization | ❌ Không check trực tiếp |
| **Assign** | Gán trực tiếp cho user | User join group → Nhận roles của group |

---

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

---

### Ví dụ thực tế:

#### Company Structure:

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

#### E-commerce System:

```
Group: Administrators
  ├─ Roles: ADMIN, USER
  ├─ Client Roles (realm-management): realm-admin
  └─ Users: admin@example.com

Group: Content Managers
  ├─ Roles: CONTENT_EDITOR, USER
  └─ Users: editor@example.com

Group: Customers
  ├─ Roles: USER
  └─ Users: customer1@example.com, customer2@example.com
```

---

### Backend Code:

**Backend vẫn check ROLES**, không quan tâm GROUP:

```java
@DeleteMapping("/admin")
@PreAuthorize("hasAuthority('ADMIN')")  // ← Check ROLE, không phải GROUP
public void deleteUser() { 
    // Chỉ users có role "ADMIN" mới gọi được
    // Không quan tâm user thuộc group nào
}

@GetMapping("/content")
@PreAuthorize("hasAuthority('CONTENT_EDITOR')")
public List<Content> getContent() {
    // Chỉ users có role "CONTENT_EDITOR"
}
```

---

## Best Practices

### 1. Tạo Roles theo chức năng:

```
Realm Roles:
├─ ADMIN         (Full access)
├─ USER          (Basic access)
├─ CONTENT_EDITOR (Can edit content)
├─ CONTENT_VIEWER (Can only view)
└─ GUEST         (Limited access)
```

---

### 2. Tạo Groups theo cấu trúc tổ chức:

```
Company
├─ Administrators
│   └─ Roles: ADMIN, USER
├─ Employees
│   ├─ Developers
│   │   └─ Roles: USER, CODE_ACCESS
│   ├─ Designers
│   │   └─ Roles: USER, DESIGN_ACCESS
│   └─ Managers
│       └─ Roles: USER, MANAGER_ACCESS
└─ Customers
    └─ Roles: GUEST, USER
```

---

### 3. Quy trình gán quyền:

```
1. Tạo Roles (quyền hạn)
   → ADMIN, USER, EDITOR...

2. Tạo Groups (tổ chức)
   → IT Team, HR Department...

3. Gán Roles cho Groups
   → IT Team có roles: USER, DEVELOPER
   → HR Department có roles: USER, HR_ACCESS

4. Users join Groups
   → User join "IT Team" → Tự động có USER, DEVELOPER
```

---

### 4. Ví dụ cho hệ thống của bạn:

**Hệ thống: E-commerce Microservices**

#### Tạo Realm Roles:

```
Realm Roles:
├─ ADMIN
├─ USER
└─ GUEST
```

#### Tạo Groups:

```
Groups:
├─ Administrators
│   ├─ Realm Roles: ADMIN, USER
│   └─ Client Roles (realm-management): realm-admin
├─ Regular Users
│   └─ Realm Roles: USER
└─ Guests
    └─ Realm Roles: GUEST
```

#### Gán users vào groups:

```
admin@example.com  → Join "Administrators"
user@example.com   → Join "Regular Users"
guest@example.com  → Join "Guests"
```

#### Backend code check roles:

```java
@DeleteMapping("/users/{id}")
@PreAuthorize("hasRole('ADMIN')")
public void deleteUser(@PathVariable String id) {
    // Chỉ users thuộc group "Administrators" 
    // (có role ADMIN) mới gọi được
}

@GetMapping("/products")
@PreAuthorize("hasAnyRole('USER', 'ADMIN')")
public List<Product> getProducts() {
    // Users thuộc "Administrators" hoặc "Regular Users"
}

@GetMapping("/public/products")
@PreAuthorize("hasAnyRole('GUEST', 'USER', 'ADMIN')")
public List<Product> getPublicProducts() {
    // Tất cả users (kể cả guests)
}
```

---

## Kết luận

**Roles**:
- 🔑 Quyền làm gì (permissions)
- ✅ Check trong code
- ✅ Lưu trong JWT token

**Groups**:
- 👥 Thuộc nhóm nào (organization)
- ❌ KHÔNG check trong code
- ✅ Tự động gán roles cho users

**Best Practice**:
- ✅ Dùng cả 2 = Quản lý hiệu quả, dễ scale
- ✅ Backend check ROLES, không check GROUPS
- ✅ Users join GROUPS → Tự động nhận ROLES

---

[← Quay lại](./README.md)
