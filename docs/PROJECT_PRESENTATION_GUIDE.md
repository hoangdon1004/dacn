# 📚 TOEIC MVP - HƯỚNG DẪN TRÌNH BÀY DỰ ÁN

## 🎯 TỔNG QUAN DỰ ÁN

### Tên dự án: TOEIC MVP (Minimal Viable Product)
**Mục đích:** Xây dựng ứng dụng web luyện thi TOEIC có hỗ trợ:
- Thi đặc tính (Exam Mode)
- Luyện tập thích ứng (Adaptive Learning)
- Theo dõi tiến độ học tập
- Quản lý câu hỏi (Admin)

---

## 🏗️ KIẾN TRÚC DỰ ÁN

### Công nghệ sử dụng:
```
Frontend:        Thymeleaf + HTML/CSS/JavaScript
Backend:         Spring Boot 3.5.8 (Java 17)
Database:        MySQL (XAMPP)
Security:        Spring Security
ORM:             Spring Data JPA + Hibernate
Build Tool:      Maven
```

### Cấu trúc thư mục (MVC Pattern):
```
src/main/java/com/project/toeicmvp/
├── config/          # Cấu hình Spring (Security, Bean, etc.)
├── controller/      # Xử lý HTTP request
├── entity/          # Định nghĩa model dữ liệu
├── repository/      # Truy cập database
├── service/         # Logic nghiệp vụ
├── dto/            # Data Transfer Object
├── util/           # Các hàm tiện ích
└── ToeicMvpApplication.java  # Main class
```

---

## 📊 ENTITY CHÍNH (DATABASE SCHEMA)

### 1. **User** (Người dùng)
```java
- userId (PK)
- email (unique)
- passwordHash
- fullName
- role (ENUM: USER / ADMIN)
- createdAt
```
**Quan hệ:** 1 User → N Exams, Nhiều câu hỏi do User tạo

### 2. **Question** (Câu hỏi TOEIC)
```java
- questionId (PK)
- content (nội dung câu hỏi)
- optionA, optionB, optionC, optionD
- correctOption (A/B/C/D)
- skillType (GRAMMAR / VOCABULARY / READING)
- explanation (giải thích đáp án)
- createdBy (Foreign Key → User)
- createdAt
```
**Lưu ý:** Dùng TEXT column vì các phần có câu hỏi dài

### 3. **Exam** (Bài thi)
```java
- examId (PK)
- userId (FK → User)
- totalScore
- vocabScore, grammarScore, readingScore
- durationSeconds
- createdAt
```
**Quan hệ:** 1 Exam → N ExamAnswers

### 4. **ExamAnswer** (Trả lời câu hỏi trong bài thi)
```java
- examAnswerId (PK)
- examId (FK)
- questionId (FK)
- selectedOption (A/B/C/D)
- isCorrect (true/false)
```

### 5. **AdaptiveExercise** (Bài luyện tập thích ứng)
```java
- exerciseId (PK)
- userId (FK)
- skillType
- difficulty (EASY / MEDIUM / HARD)
- totalQuestion
- correctCount
- accuracy
- createdAt
```

### 6. **AdaptiveAnswer** (Trả lời trong luyện tập thích ứng)
```java
- answerId (PK)
- exerciseId (FK)
- questionId (FK)
- selectedOption
- isCorrect
```

---

## 🎮 CHỨC NĂNG CHÍNH

### 👤 **1. Authentication & Authorization**
- **Login/Register**: Đăng nhập bằng email/password
- **Role-based Access**: 
  - USER: Thi, luyện tập, xem tiến độ
  - ADMIN: Quản lý câu hỏi, quản lý bài thi của user
- **Password Security**: Hash password bằng Spring Security

### 📝 **2. Exam Mode (Thi Thực Tế)**
**Controller:** `ExamController.java`, `ExamWebController.java`
- Tạo bài thi
- Hiển thị câu hỏi tuần tự
- Ghi lại đáp án người dùng
- Chấm điểm tự động
- Hiển thị kết quả:
  - Tổng điểm
  - Điểm từng kỹ năng (Grammar, Vocabulary, Reading)
  - Độ chính xác (%)

**Flow:**
```
1. User chọn "Start Exam"
2. Hệ thống tạo Exam record
3. Random lấy 100 câu hỏi từ DB
4. Hiển thị từng câu, user chọn A/B/C/D
5. Khi submit → tính điểm → lưu ExamAnswers
```

### 🧠 **3. Adaptive Learning (Luyện Tập Thích Ứng)**
**Controller:** `AdaptiveController.java`
**Service:** `AdaptiveService.java`

**Khái niệm:**
- Dựa trên độ chính xác của user, hệ thống tự động:
  - Tăng độ khó nếu user làm tốt
  - Giảm độ khó nếu user làm yếu
  - Tập trung vào kỹ năng yếu

**Cấu hình** (application.properties):
```
adaptive.min-exercise-count=20     # Tối thiểu 20 câu
adaptive.max-exercise-count=30     # Tối đa 30 câu
adaptive.weak-skill-threshold=70   # Kỹ năng yếu < 70%
adaptive.min-accuracy-good=80      # Độ chính xác tốt ≥ 80%
adaptive.min-accuracy-excellent=90 # Độ chính xác xuất sắc ≥ 90%
```

**Flow:**
```
1. User bắt đầu "Adaptive Exercise"
2. Hệ thống lấy lịch sử kỹ năng yếu
3. Tạo bộ câu hỏi 20-30 câu từ kỹ năng yếu
4. Sau mỗi câu, nếu accuracy ≥ 80% → tăng độ khó
5. Lưu kết quả vào AdaptiveExercise/AdaptiveAnswer
```

### 📊 **4. Progress Tracking (Theo Dõi Tiến Độ)**
**Controller:** `ProgressController.java`
**Service:** `ProgressService.java`

Hiển thị:
- Tổng bài thi đã làm
- Tổng điểm bình quân
- Độ chính xác từng kỹ năng (Grammar, Vocab, Reading)
- Biểu đồ tiến độ qua thời gian
- Luyện tập gần đây

### 🔧 **5. Admin Management**
**Controller:** `AdminExamController.java`, `QuestionWebController.java`

Admin có thể:
- ✅ **Quản lý câu hỏi:**
  - Thêm câu hỏi (Create)
  - Chỉnh sửa câu hỏi (Update)
  - Xóa câu hỏi (Delete)
  - Lọc theo kỹ năng (Grammar, Vocab, Reading)
  
- ✅ **Quản lý user:**
  - Xem lịch sử thi của user
  - Xem điểm và kết quả chi tiết
  - Tùy chọn reset dữ liệu user

---

## 🔐 SECURITY & AUTHENTICATION

### Spring Security Setup:
```
- Mã hóa password: BCrypt
- Session Management: Cookie-based
- CSRF Protection: Enabled (Thymeleaf)
- Role-based Authorization:
  - /admin/** → chỉ ADMIN
  - /user/** → USER + ADMIN
  - /login, /register → PUBLIC
```

### Tài khoản mặc định:
```
Admin:
  Email: admin@toeic.com
  Password: Admin@123
  Role: ADMIN

User:
  Email: user@toeic.com
  Password: User@123
  Role: USER
```

---

## 💾 DATABASE RELATIONSHIPS

```
User
├── 1 → N Exams (user_id)
├── 1 → N Questions (created_by)
└── 1 → N AdaptiveExercises

Question
├── N → 1 User (created_by)
├── 1 → N ExamAnswers
└── 1 → N AdaptiveAnswers

Exam
├── N → 1 User (user_id)
└── 1 → N ExamAnswers

ExamAnswer
├── N → 1 Exam (exam_id)
└── N → 1 Question (question_id)

AdaptiveExercise
├── N → 1 User (user_id)
└── 1 → N AdaptiveAnswers

AdaptiveAnswer
├── N → 1 AdaptiveExercise
└── N → 1 Question
```

---

## 🌐 MAIN CONTROLLERS OVERVIEW

### **AuthController**
- `POST /login` - Xác thực người dùng
- `POST /register` - Đăng ký tài khoản mới
- `GET /logout` - Đăng xuất

### **ExamController (API)**
- `GET /api/exams/start` - Bắt đầu bài thi
- `POST /api/exams/{examId}/submit` - Nộp bài thi
- `GET /api/exams/{examId}/result` - Xem kết quả

### **ExamWebController (Web UI)**
- `GET /exam/start` - Trang bắt đầu thi
- `GET /exam/take/{examId}` - Trang làm bài thi
- `GET /exam/result/{examId}` - Trang xem kết quả

### **AdaptiveController (API)**
- `GET /api/adaptive/start` - Bắt đầu luyện tập
- `POST /api/adaptive/{exerciseId}/next` - Lấy câu hỏi tiếp theo
- `POST /api/adaptive/{exerciseId}/submit-answer` - Nộp đáp án

### **ProgressController**
- `GET /api/progress/summary` - Tóm tắt tiến độ
- `GET /api/progress/skills` - Thống kê từng kỹ năng
- `GET /api/progress/history` - Lịch sử bài thi

### **QuestionWebController (Admin)**
- `GET /admin/questions` - Danh sách câu hỏi
- `POST /admin/questions/add` - Thêm câu hỏi
- `PUT /admin/questions/{id}` - Chỉnh sửa câu hỏi
- `DELETE /admin/questions/{id}` - Xóa câu hỏi

### **DashboardController**
- `GET /dashboard` - Bảng điều khiển chính
- `GET /admin/dashboard` - Bảng điều khiển admin
- `GET /user/dashboard` - Bảng điều khiển user

---

## 🚀 CÁCH CHẠY DỰ ÁN

### 1. Chuẩn bị Database
```bash
# Mở XAMPP, khởi động MySQL
# Tạo database (tự động nếu ddl-auto=update)
```

### 2. Build & Run
```bash
# Option 1: Maven
mvn clean install
mvn spring-boot:run

# Option 2: JAR
mvn clean package -DskipTests
java -jar target/toeic-mvp-0.0.1-SNAPSHOT.jar
```

### 3. Truy cập
```
URL: http://localhost:8080
Login: admin@toeic.com / Admin@123
```

---

## 🎨 FRONTEND PAGES

### Public Pages
- `/login` - Trang đăng nhập
- `/register` - Trang đăng ký

### User Pages
- `/user/dashboard` - Bảng điều khiển user
- `/exam/start` - Trang bắt đầu bài thi
- `/exam/take/{id}` - Trang làm bài thi
- `/exam/result/{id}` - Kết quả bài thi
- `/user/progress` - Xem tiến độ học tập

### Admin Pages
- `/admin/dashboard` - Bảng điều khiển admin
- `/admin/questions` - Quản lý câu hỏi
- `/admin/exams` - Xem bài thi của user

---

## 📈 ĐIỂM NỔI BẬT CỦA DỰ ÁN

### ✅ Ưu điểm
1. **Adaptive Learning**: Tự động điều chỉnh độ khó dựa trên tiến độ user
2. **Role-based Access Control**: Phân quyền User/Admin rõ ràng
3. **Real-time Scoring**: Chấm điểm tự động sau mỗi bài thi
4. **Skill-based Analytics**: Phân tích từng kỹ năng (Grammar, Vocab, Reading)
5. **Responsive UI**: Giao diện web hiện đại với Thymeleaf + CSS
6. **Database Relationships**: Mô hình dữ liệu rõ ràng, chuẩn hóa tốt

### 📊 Metrics
- **Tổng Entity**: 6 bảng
- **Controllers**: 14 file
- **Services**: 6 interfaces + implementations
- **Lines of Code**: ~3000+ LOC

---

## ❓ CÂU HỎI THƯỜNG GẶP TRONG TRÌNH BÀY

### 1. **Hệ thống Adaptive Learning hoạt động như thế nào?**
> Dựa trên độ chính xác của user (accuracy %), hệ thống:
> - Nếu accuracy ≥ 80% → tăng độ khó lên level tiếp theo
> - Nếu accuracy < 70% → giảm độ khó, tập trung kỹ năng yếu
> - Mục tiêu: Cá nhân hóa trải nghiệm học tập

### 2. **Làm sao phân biệt Exam Mode và Adaptive?**
> - **Exam Mode**: Thi thực tế, 100 câu, 180 giây, chấm điểm cuối
> - **Adaptive**: Luyện tập 20-30 câu, độ khó tự động, tập trung yếu điểm

### 3. **Security được bảo vệ thế nào?**
> - Password hash bằng BCrypt (không lưu plaintext)
> - Spring Security quản lý session
> - Role-based authorization (ADMIN/USER)
> - CSRF protection cho form

### 4. **Database lưu trữ gì?**
> - User: Thông tin người dùng
> - Question: Ngân hàng câu hỏi TOEIC
> - Exam: Kết quả bài thi
> - ExamAnswer: Chi tiết trả lời từng câu
> - AdaptiveExercise/Answer: Dữ liệu luyện tập

### 5. **Scale được tới mấy user?**
> - MVP hiện tại: 100-500 users
> - Để scale lên cần: cache (Redis), load balancing, DB optimization

---

## 🔧 CÁC CÔNG NGHỆ & CONCEPTS SỬ DỤNG

### Backend
- **Spring Boot 3.5.8**: Framework chính
- **Spring Data JPA**: ORM, query builder
- **Hibernate**: Mapping Object → Database
- **Spring Security**: Authentication & Authorization
- **Lombok**: Giảm boilerplate code (@Data, @Getter/@Setter)
- **MySQL Driver**: JDBC connector

### Frontend
- **Thymeleaf**: Template engine, server-side rendering
- **HTML5/CSS3**: Markup & styling
- **JavaScript**: Client-side logic, form validation
- **Bootstrap/Custom CSS**: Responsive design

### DevOps
- **Maven**: Build & dependency management
- **Git**: Version control (nếu có)
- **XAMPP/MySQL**: Local development database

---

## 📝 ĐỀ XUẤT CẢI THIỆN (Nếu có thời gian)

1. **Frontend Enhancement**
   - Thêm biểu đồ (Chart.js/D3.js) cho progress
   - Responsive design cho mobile

2. **Backend Optimization**
   - Caching (Redis) cho questions
   - Pagination cho danh sách lớn
   - API Rate Limiting

3. **New Features**
   - Export kết quả (PDF/Excel)
   - Email notification
   - Leaderboard
   - Mock test templates

4. **Deployment**
   - Docker containerization
   - AWS/Heroku deployment
   - CI/CD pipeline (GitHub Actions)

---

## 🎓 KẾT LUẬN

TOEIC MVP là một **ứng dụng web full-stack** hoàn chỉnh với:
- ✅ Backend logic vững chắc (Spring Boot, JPA)
- ✅ Database thiết kế chuẩn (Normalization)
- ✅ Security bảo vệ tốt (Spring Security)
- ✅ AI/ML concept cơ bản (Adaptive Learning)
- ✅ Frontend user-friendly (Thymeleaf + CSS)

**Đủ để là một dự án đồ án chuyên ngành chất lượng!** 🎉

---

**Ghi chú:** Sử dụng tài liệu này để trình bày, giải thích chi tiết từng phần và sẵn sàng trả lời câu hỏi từ giáo viên hướng dẫn.
