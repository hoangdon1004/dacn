# 📚 HƯỚNG DẪN NHẬP CÂU HỎI MẪU VÀO NGÂN HÀNG

## 📋 Các file có sẵn:
- `sample_questions.json` - Format JSON (khuyên dùng cho API)
- `sample_questions.csv` - Format CSV (dùng Excel hoặc direct import)
- `SAMPLE_QUESTIONS_GUIDE.md` - File hướng dẫn này
- `insert_sample_questions.sql` - Script SQL để insert trực tiếp

---

## 🎯 Cách 1: Import qua API (Khuyên dùng)

### Bước 1: Format file JSON
File `sample_questions.json` đã được định dạng sẵn theo QuestionImportDto

### Bước 2: Gọi API batch-create
```bash
curl -X POST http://localhost:8080/api/questions/batch-create \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer YOUR_TOKEN" \
  -d @sample_questions.json
```

### Hoặc dùng Postman:
1. Mở Postman
2. POST request: `http://localhost:8080/api/questions/batch-create`
3. Headers:
   - Content-Type: application/json
   - Authorization: Bearer {token}
4. Body (raw JSON):
   - Copy nội dung từ `sample_questions.json`
5. Click Send

---

## 🎯 Cách 2: Insert trực tiếp vào Database (SQL)

### Bước 1: Mở MySQL Workbench hoặc Command Line
```bash
mysql -u root -p toeic_mvp_db
```

### Bước 2: Chạy script SQL
```sql
-- Lấy user ID (thay 'admin@example.com' bằng email admin)
SELECT @user_id := user_id FROM users WHERE email = 'admin@example.com';

-- Insert question 1
INSERT INTO questions (content, option_a, option_b, option_c, option_d, correct_option, skill_type, explanation, is_deleted, created_by, created_at)
VALUES (
  'Which of the following best describes the main idea of the passage?',
  'Renewable energy is more expensive than fossil fuels',
  'Renewable energy has become increasingly competitive and widely adopted',
  'Solar power is the only viable renewable energy source',
  'Governments should ban the use of fossil fuels immediately',
  'B',
  'READING',
  'The passage states that renewable energy has "expanded significantly" and "become increasingly cost-competitive." Option B correctly summarizes this main idea, while the other options either contradict the passage or are too extreme.',
  FALSE,
  @user_id,
  NOW()
);

-- ... (Repeat for other questions)
```

Hoặc chạy file đã chuẩn bị:
```bash
mysql -u root -p toeic_mvp_db < insert_sample_questions.sql
```

---

## 🎯 Cách 3: Import qua Excel/CSV

### Bước 1: Mở file CSV
File `sample_questions.csv` có thể mở với Excel

### Bước 2: Chỉnh sửa nếu cần

### Bước 3: Upload vào ứng dụng
- Nếu ứng dụng có UI upload → Upload file này
- Nếu không, sử dụng Cách 1 hoặc Cách 2

---

## 📊 Chi tiết các câu hỏi mẫu

### Phân bố theo Skill Type:
- **READING**: 6 câu (1, 7, 9)
- **VOCABULARY**: 4 câu (2, 6, 8, 12)
- **GRAMMAR**: 5 câu (3, 4, 5, 10, 11)
- **LISTENING**: 3 câu (13, 14, 15)

**Tổng cộng: 15 câu hỏi mẫu**

### Phân bố theo Độ khó:
- **Easy**: Câu 1-5 (Hiểu cơ bản, ngữ pháp đơn)
- **Medium**: Câu 6-10 (Hiểu sâu, ngữ pháp phức tạp)
- **Hard**: Câu 11-15 (Phân tích, conditional, listening comprehension)

---

## ✅ Các câu hỏi mẫu bao gồm:

### 1️⃣ Reading Comprehension (Reading + Vocabulary)
- Câu 1: Main idea
- Câu 7: Information NOT mentioned
- Câu 9: Specific information

### 2️⃣ Vocabulary (Synonym, Word meaning)
- Câu 2: Find synonym for "expand"
- Câu 6: Choose appropriate adjective
- Câu 8: Understand "overhead costs"
- Câu 12: Choose appropriate adverb

### 3️⃣ Grammar (Tenses, Conditionals, Prepositions)
- Câu 3: Preposition usage
- Câu 4: Negative form
- Câu 5: Third conditional
- Câu 10: Tense consistency
- Câu 11: Present perfect tense

### 4️⃣ Listening Comprehension
- Câu 13: Main purpose
- Câu 14: Specific detail
- Câu 15: Information recall

---

## 🛠️ Hướng dẫn tạo thêm câu hỏi mẫu

### Format JSON template:
```json
{
  "number": 16,
  "text": "Nội dung câu hỏi",
  "type": "MULTIPLE_CHOICE",
  "passage": "Đoạn văn (nếu có, nếu không để null hoặc xóa dòng này)",
  "options": [
    {"label": "A", "text": "Đáp án A"},
    {"label": "B", "text": "Đáp án B"},
    {"label": "C", "text": "Đáp án C"},
    {"label": "D", "text": "Đáp án D"}
  ],
  "correctAnswer": "B",
  "explanation": "Giải thích chi tiết tại sao đáp án B là đúng",
  "skillType": "READING|VOCABULARY|GRAMMAR|LISTENING"
}
```

---

## 🚨 Lưu ý quan trọng

1. **Tối ưu hóa tên tệp**: Không sử dụng ký tự đặc biệt hoặc dấu cách
2. **Mã hóa**: Đảm bảo file được lưu với mã hóa UTF-8 (cho dấu tiếng Việt)
3. **Xác nhận dữ liệu**: 
   - Kiểm tra correctAnswer phải là A, B, C hoặc D
   - Kiểm tra skillType phải là: READING, VOCABULARY, GRAMMAR, LISTENING
   - Kiểm tra có đúng 4 options không
4. **Duplicates**: Hệ thống sẽ tự động bỏ qua câu hỏi trùng lặp

---

## 🎓 Ví dụ: Cách tạo câu hỏi cho các phần TOEIC khác nhau

### Part 1 & 2: Listening
```json
{
  "number": 20,
  "text": "What does the man suggest doing?",
  "skillType": "LISTENING",
  "options": [
    {"label": "A", "text": "Call the service department"},
    {"label": "B", "text": "Wait for the repair"},
    {"label": "C", "text": "Replace the equipment"}
  ],
  ...
}
```

### Part 3 & 4: Conversation/Presentation
```json
{
  "number": 21,
  "text": "Why did the woman call the company?",
  "passage": "AUDIO: Female voice...",
  "skillType": "LISTENING",
  ...
}
```

### Part 5 & 6: Reading Grammar
```json
{
  "number": 22,
  "text": "The report ___ by next Friday.",
  "skillType": "GRAMMAR",
  "options": [
    {"label": "A", "text": "must complete"},
    {"label": "B", "text": "must be completed"},
    {"label": "C", "text": "must have completed"}
  ],
  ...
}
```

### Part 7: Reading Comprehension
```json
{
  "number": 23,
  "text": "What is the main purpose of the email?",
  "passage": "Dear Customer, Thank you for your inquiry...",
  "skillType": "READING",
  ...
}
```

---

## 📈 Tiếp theo

1. Sau khi import, kiểm tra câu hỏi trong admin dashboard
2. Tạo thêm câu hỏi cho các phần TOEIC khác (Part 1, 2, 3, 4)
3. Tạo đề thi mẫu bằng cách random select 100 câu
4. Test adaptive learning: Làm bài → xem hệ thống có recommend câu phù hợp không

---

**Chúc bạn học tập vui vẻ! 🎉**
