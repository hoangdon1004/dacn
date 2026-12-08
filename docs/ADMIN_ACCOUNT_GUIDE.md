# 🔐 Hướng Dẫn Tạo Tài Khoản Admin - MVP TOEIC

## ✅ Tài Khoản Admin & User Mặc Định

Ứng dụng sẽ tự động tạo 2 tài khoản khi khởi động lần đầu:

### 👨‍💼 **Tài Khoản Admin**
```
📧 Email: admin@toeic.com
🔑 Password: Admin@123
👤 Role: ADMIN
🔐 Quyền: Truy cập /admin/dashboard và quản lý hệ thống
```

### 👤 **Tài Khoản User Thường**
```
📧 Email: user@toeic.com
🔑 Password: User@123
👤 Role: USER
🔐 Quyền: Truy cập /dashboard và làm bài thi
```

---

## 🚀 Cách Sử Dụng

### **Bước 1: Rebuild & Restart Application**
```bash
# Clean build
mvn clean package -DskipTests

# Hoặc dùng Spring Boot
./mvnw spring-boot:run
```

### **Bước 2: Kiểm Tra Console**
Khi ứng dụng khởi động, bạn sẽ thấy:
```
========================================
✅ Tài khoản Admin đã được tạo!
========================================
📧 Email: admin@toeic.com
🔑 Password: Admin@123
👤 Role: ADMIN
🔗 Link: http://localhost:8080/login
========================================

========================================
✅ Tài khoản User đã được tạo!
========================================
📧 Email: user@toeic.com
🔑 Password: User@123
👤 Role: USER
🔗 Link: http://localhost:8080/login
========================================
```

### **Bước 3: Login**
1. Truy cập: `http://localhost:8080/login`
2. Nhập email và password
3. Click "Đăng nhập"

---

## 🎯 Hành Vi Redirect

Sau khi login thành công:

| Tài khoản | Role | Redirect tới |
|-----------|------|-------------|
| admin@toeic.com | ADMIN | `/admin/dashboard` |
| user@toeic.com | USER | `/dashboard` |

---

## 📁 Cấu Trúc Files Thay Đổi

```
src/main/java/com/project/toeicmvp/
└── util/
    └── AdminInitializer.java          ✅ TẠO MỚI
            ↳ Tự động tạo tài khoản khi khởi động

CREATE_ADMIN_ACCOUNT.sql              ✅ TẠO MỚI
    ↳ Script SQL nếu muốn tạo thủ công
```

---

## 🔧 Nếu Tài Khoản Đã Tồn Tại

`AdminInitializer` sẽ **không tạo lại** nếu tài khoản đã tồn tại. 

### **Để reset tài khoản:**

#### **Cách 1: Xóa dữ liệu trong Database**
```sql
DELETE FROM users WHERE email = 'admin@toeic.com';
DELETE FROM users WHERE email = 'user@toeic.com';

-- Hoặc xóa tất cả
DELETE FROM users;
```

Rồi restart ứng dụng - nó sẽ tạo lại tài khoản mặc định.

#### **Cách 2: Chỉnh sửa AdminInitializer.java**
Xóa điều kiện check và tạo lại luôn:
```java
// Bỏ qua điều kiện kiểm tra
User admin = new User();
admin.setEmail("admin@toeic.com");
// ... set fields
userRepository.save(admin);
```

---

## 🛡️ Bảo Mật

### **Password Hashing**
- Mật khẩu được mã hóa bằng **BCrypt** (một cách mã hóa an toàn)
- Database không lưu mật khẩu gốc, chỉ lưu hash
- Không thể khôi phục mật khẩu từ hash

### **Tạo Tài Khoản Thủ Công**

Nếu muốn tạo thêm tài khoản admin khác:

**Cách 1: Qua SQL (sau khi tạo user thường)**
```sql
UPDATE users 
SET role = 'ADMIN' 
WHERE email = 'your-email@example.com';
```

**Cách 2: Tạo API endpoint** (tùy chọn)
```java
@PostMapping("/api/admin/create-admin")
@PreAuthorize("hasRole('ADMIN')")
public ResponseEntity<?> createAdmin(@RequestBody UserRequest request) {
    User admin = new User();
    admin.setEmail(request.getEmail());
    admin.setFullName(request.getFullName());
    admin.setPasswordHash(passwordEncoder.encode(request.getPassword()));
    admin.setRole(User.UserRole.ADMIN);
    userRepository.save(admin);
    return ResponseEntity.ok("Admin created");
}
```

---

## 📊 Cấu Trúc Database

Khi ứng dụng chạy, Hibernate sẽ tự động tạo bảng `users` với cột:

```sql
CREATE TABLE users (
    user_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    email VARCHAR(255) UNIQUE NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    full_name VARCHAR(255),
    role VARCHAR(50) DEFAULT 'USER' NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
```

---

## ✨ Tính Năng AdminInitializer

| Tính năng | Mô tả |
|----------|-------|
| **Auto Create** | Tự động tạo tài khoản khi khởi động |
| **Check Exist** | Kiểm tra xem tài khoản đã tồn tại chưa |
| **No Duplicate** | Không tạo lại nếu đã tồn tại |
| **Console Log** | In thông tin tài khoản lên console |
| **Secure Hash** | Mật khẩu được mã hóa bằng BCrypt |

---

## 🎓 Ví Dụ Login Flow

```
1. Người dùng truy cập: http://localhost:8080/login
   ↓
2. Nhập email: admin@toeic.com
   Password: Admin@123
   ↓
3. Spring Security kiểm tra credentials
   ↓
4. AuthController gọi home() method
   ↓
5. Check role: 
   - Nếu ADMIN → redirect /admin/dashboard
   - Nếu USER → redirect /dashboard
   ↓
6. Hiển thị dashboard phù hợp
```

---

## ⚠️ Troubleshooting

### **P: Không thấy console output**
**A:** Kiểm tra console của IDE hoặc terminal khi chạy `mvn spring-boot:run`

### **P: Login không được**
**A:** 
1. Kiểm tra tài khoản có trong database: `SELECT * FROM users;`
2. Kiểm tra database connection trong logs
3. Xóa bảng users và restart app

### **P: Muốn đổi mật khẩu mặc định**
**A:** Sửa trong `AdminInitializer.java`:
```java
admin.setPasswordHash(passwordEncoder.encode("Mật khẩu mới"));
```

### **P: Muốn tắt tự động tạo tài khoản**
**A:** Comment lại class `AdminInitializer`:
```java
// @Component  // Comment dòng này
public class AdminInitializer implements CommandLineRunner {
```

---

## 🔄 Quy Trình Phát Triển Tiếp Theo

Sau khi login được, bạn có thể:

1. **Tạo thêm API endpoints** cho admin
2. **Tạo các template** cho `/admin/users`, `/admin/exams`, etc.
3. **Thêm validation & authorization** cho từng endpoint
4. **Tạo admin panel** hoàn chỉnh

---

**Ngày cập nhật**: 28/11/2025  
**Phiên bản**: v1.0 - Auto Admin Creation
