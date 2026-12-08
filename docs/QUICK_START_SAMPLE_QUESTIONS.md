# 🚀 QUICK START - NHẬP CÂU HỎI MẪU

## ⚡ Cách nhanh nhất (SQL - 2 phút)

### 1. Mở terminal và kết nối MySQL:
```bash
mysql -u root -p
```

### 2. Chọn database:
```sql
USE toeic_mvp_db;
```

### 3. Kiểm tra email admin của bạn:
```sql
SELECT user_id, email FROM users WHERE role = 'ADMIN';
```

### 4. Cập nhật file SQL:
- Mở file `insert_sample_questions.sql`
- Tìm dòng: `SET @admin_id = (SELECT user_id FROM users WHERE email = 'admin@example.com'...`
- Thay `'admin@example.com'` bằng email admin thực tế của bạn

### 5. Chạy script:
```sql
source insert_sample_questions.sql;
```

✅ Done! 15 câu hỏi đã được thêm vào database

---

## 📱 Cách 2: Dùng API (Swagger)

### 1. Đảm bảo app đang chạy:
```bash
mvn spring-boot:run
```

### 2. Mở Swagger UI:
```
http://localhost:8080/swagger-ui.html
```

### 3. Tìm endpoint `/api/questions/batch-create`

### 4. Click "Try it out"

### 5. Copy nội dung từ `sample_questions.json` vào Request Body

### 6. Click "Execute"

✅ Câu hỏi được import thành công!

---

## 📊 Danh sách câu hỏi mẫu

| # | Type | Content | Skill Type |
|----|------|---------|-----------|
| 1 | Reading | Main idea of renewable energy passage | READING |
| 2 | Vocabulary | Synonym for "expand" | VOCABULARY |
| 3 | Grammar | Preposition "in order to" | GRAMMAR |
| 4 | Grammar | Present tense negative form | GRAMMAR |
| 5 | Grammar | Third conditional "had invested" | GRAMMAR |
| 6 | Vocabulary | Adjective "compelling" | VOCABULARY |
| 7 | Reading | Benefits NOT mentioned about remote work | READING |
| 8 | Vocabulary | Meaning of "overhead costs" | VOCABULARY |
| 9 | Reading | Challenge of remote work | READING |
| 10 | Grammar | Tense consistency in past | GRAMMAR |
| 11 | Grammar | Present perfect "has brought" | GRAMMAR |
| 12 | Vocabulary | Adjective "strategic" | VOCABULARY |
| 13 | Listening | Main purpose of announcement | LISTENING |
| 14 | Listening | When to submit payment | LISTENING |
| 15 | Listening | Source of keynote speakers | LISTENING |

**Total: 15 questions**
- READING: 3 (Q1, Q7, Q9)
- VOCABULARY: 4 (Q2, Q6, Q8, Q12)
- GRAMMAR: 5 (Q3, Q4, Q5, Q10, Q11)
- LISTENING: 3 (Q13, Q14, Q15)

---

## 🔍 Xác nhận import thành công

### Qua Database:
```sql
SELECT COUNT(*) as total_questions FROM questions;
SELECT skill_type, COUNT(*) as count FROM questions GROUP BY skill_type;
```

### Qua Admin UI:
1. Đăng nhập với tài khoản admin
2. Vào "Quản lý câu hỏi"
3. Filter by skill type: READING, VOCABULARY, GRAMMAR, LISTENING
4. Xác nhận 15 câu mới

### Qua API:
```bash
curl http://localhost:8080/api/questions \
  -H "Authorization: Bearer YOUR_TOKEN"
```

---

## 💡 Tiếp theo

1. **Test Adaptive Learning**: Làm bài tập adaptive, xem hệ thống có recommend câu phù hợp
2. **Tạo Exam**: Tạo đề thi với 100 câu ngẫu nhiên từ 15 câu mẫu
3. **Thêm câu hỏi**: Dùng template JSON để tạo thêm câu cho các Part TOEIC khác
4. **Check Coverage**: Đảm bảo toàn bộ 4 skill type có đủ câu hỏi

---

## 📂 File tham khảo:

- `sample_questions.json` ← Dùng cho API import
- `sample_questions.csv` ← Dùng cho Excel hoặc manual import
- `insert_sample_questions.sql` ← Dùng cho SQL direct insert
- `SAMPLE_QUESTIONS_GUIDE.md` ← Hướng dẫn chi tiết

**Chọn cách phù hợp với bạn! 🎯**
