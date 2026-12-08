# 🚀 TỰ ĐỘNG CHẠY SCRIPT TẠO ADMIN

## ✅ ĐIỀU GÌ ĐÃ ĐƯỢC THỰC HIỆN

### 1️⃣ **DataInitializationRunner.java**
- Tự động chạy script SQL `data-init.sql` khi ứng dụng khởi động
- Sử dụng `ScriptUtils` từ Spring Framework
- Xử lý lỗi gracefully nếu file không tồn tại

### 2️⃣ **data-init.sql**
- Script tạo tài khoản admin và user
- Sử dụng `INSERT IGNORE` để tránh duplicate entries
- Password: `Admin@123` (hashed with BCrypt)

### 3️⃣ **AdminInitializer.java (Cập nhật)**
- Kiểm tra xem tài khoản đã tồn tại chưa
- Nếu không → Tạo mới
- Hiển thị thông tin tài khoản lên console
- Đếm tổng số user trong hệ thống

### 4️⃣ **application.properties (Cập nhật)**
Thêm 3 dòng cấu hình:
```properties
spring.sql.init.mode=always
spring.sql.init.data-locations=classpath:data-init.sql
spring.sql.init.continue-on-error=true
```

---

## 📋 QUY TRÌNH KHỞI ĐỘNG

```
Application Start
    ↓
1. Hibernate tạo schema (nếu cần)
    ↓
2. Spring SQL Initializer chạy data-init.sql
    ├─ INSERT IGNORE admin@toeic.com
    └─ INSERT IGNORE user@toeic.com
    ↓
3. AdminInitializer.run() được gọi
    ├─ Kiểm tra admin tồn tại?
    ├─ Kiểm tra user tồn tại?
    └─ In console output
    ↓
4. Application khởi động xong
```

---

## 🎯 CÁCH SỬ DỤNG

### **Lần đầu khởi động:**
```bash
mvn clean package -DskipTests
mvn spring-boot:run
```

**Hoặc:**
```bash
java -jar target/toeic-mvp-0.0.1-SNAPSHOT.jar
```

### **Xem Console Output:**
```
========================================
🔍 Kiểm tra và tạo tài khoản mặc định...
========================================

✅ TÀI KHOẢN ADMIN ĐÃ TẠO:
   📧 Email: admin@toeic.com
   🔑 Password: Admin@123
   👤 Role: ADMIN

✅ TÀI KHOẢN USER ĐÃ TẠO:
   📧 Email: user@toeic.com
   🔑 Password: User@123
   👤 Role: USER

========================================
📊 TỔNG SỐ TÀI KHOẢN: 2
========================================
🔗 Login: http://localhost:8080/login
========================================
```

---

## 🔄 QUY TRÌNH CHẠY LẦN TIẾP THEO

Khi khởi động lần thứ 2, 3, ...:

1. **data-init.sql** chạy lại nhưng `INSERT IGNORE` không tạo duplicate
2. **AdminInitializer** phát hiện tài khoản đã tồn tại, không tạo lại
3. Hiển thị: "ℹ️  Admin account đã tồn tại (admin@toeic.com)"

**→ Kết quả: Chỉ có 2 tài khoản, không bao giờ có duplicate!**

---

## 📁 FILES ĐÃ THAY ĐỔI

```
✅ src/main/java/com/project/toeicmvp/util/
   ├── AdminInitializer.java (CẬP NHẬT - Logic cải tiến)
   └── DataInitializationRunner.java (TẠO MỚI - Chạy SQL)

✅ src/main/resources/
   ├── data-init.sql (TẠO MỚI - Script tạo account)
   └── application.properties (CẬP NHẬT - Thêm SQL config)
```

---

## 🔐 TÀI KHOẢN MẶC ĐỊNH

| Email | Password | Role | Dashboard |
|-------|----------|------|-----------|
| admin@toeic.com | Admin@123 | ADMIN | /admin/dashboard ⚙️ |
| user@toeic.com | User@123 | USER | /dashboard 📊 |

---

## ⚙️ CỐ HẠNG CONFIGURATION

### application.properties
```properties
spring.sql.init.mode=always
# always = chạy mỗi lần (thích hợp cho phát triển)
# never = không chạy (thích hợp cho production)
# defer = chạy sau khi Hibernate

spring.sql.init.data-locations=classpath:data-init.sql
# Đường dẫn file SQL trong resources

spring.sql.init.continue-on-error=true
# true = tiếp tục nếu gặp lỗi (INSERT IGNORE fail)
# false = dừng nếu gặp lỗi
```

---

## 🛡️ AN TOÀN DỮ LIỆU

### **Cơ chế Không Duplicate:**

**Phương pháp 1: SQL INSERT IGNORE**
```sql
INSERT IGNORE INTO users (email, ...)
VALUES ('admin@toeic.com', ...);
```
→ Nếu email đã tồn tại (UNIQUE constraint), bỏ qua

**Phương pháp 2: Java Check**
```java
if (!userRepository.findByEmail("admin@toeic.com").isPresent()) {
    // Chỉ tạo nếu chưa tồn tại
}
```

**→ Cả 2 phương pháp cùng hoạt động để đảm bảo an toàn**

---

## 🔧 TROUBLESHOOTING

### **P: Script không chạy**
A: Kiểm tra:
1. File `data-init.sql` có trong `src/main/resources/`?
2. Có lỗi SQL? Check console
3. Database connection có tốt?

### **P: Tài khoản bị duplicate**
A: 
1. Xóa tài khoản cũ: `DELETE FROM users;`
2. Restart application
3. Sẽ tạo lại mà không duplicate

### **P: Muốn tắt tự động tạo**
A: Sửa application.properties:
```properties
spring.sql.init.mode=never
```
Rồi comment `@Component` trong AdminInitializer

### **P: Muốn chạy script khác**
A: Tạo file SQL mới trong `resources/`:
```properties
spring.sql.init.data-locations=classpath:your-script.sql
```

---

## ✨ TIẾP THEO

1. ✅ Login thử admin account
2. ✅ Truy cập `/admin/dashboard`
3. ✅ Tạo template cho `/admin/users`, `/admin/exams`, etc.
4. ✅ Tạo API endpoints để CRUD users, exams

---

**Chuẩn bị xong!** 🎉  
Script sẽ tự động chạy mỗi khi ứng dụng khởi động!
