# 🎓 TOEIC MVP - Sample Questions Package

## 📦 Package Contents

Gói này chứa **15 câu hỏi mẫu** cho TOEIC MVP được chuẩn bị sẵn sàng để import vào database.

### 📋 Danh sách file:

```
SAMPLE QUESTIONS FILES:
├── sample_questions_formatted.txt          ✨ Plain text (dễ đọc nhất)
├── sample_questions_beautiful.html         🎨 HTML với CSS (in ấn đẹp)
├── sample_questions.json                   🔌 JSON format (cho API)
├── sample_questions.csv                    📊 CSV format (Excel)
├── insert_sample_questions.sql             🗄️ SQL script (insert trực tiếp)
└── sample_questions.html                   📄 HTML table format

HƯỚNG DẪN SỬ DỤNG:
├── FILE_SUMMARY.txt                        ⭐ TỈM TẮT NHANH (bắt đầu từ đây!)
├── HOW_TO_USE_SAMPLE_QUESTIONS.md          📖 Hướng dẫn chi tiết
├── QUICK_START_SAMPLE_QUESTIONS.md         🚀 Quick start
└── SAMPLE_QUESTIONS_GUIDE.md               📚 Guide đầy đủ
```

---

## 🎯 Bắt đầu nhanh (2 phút)

### Cách 1: Xem & In
```bash
1. Mở: sample_questions_beautiful.html
2. Ctrl+P → In hoặc Save as PDF
```

### Cách 2: Import vào Database (Nhanh nhất)
```sql
-- Bước 1: Mở MySQL
mysql -u root -p toeic_mvp_db

-- Bước 2: Chạy script (nhớ đổi email admin)
source insert_sample_questions.sql;
```

### Cách 3: Import qua API
```bash
# POST sample_questions.json content to:
POST http://localhost:8080/api/questions/batch-create
```

---

## 📊 Thông tin Package

| Thuộc tính | Chi tiết |
|-----------|----------|
| **Total Questions** | 15 |
| **Reading** | 3 câu (Q1, Q7, Q9) |
| **Vocabulary** | 4 câu (Q2, Q6, Q8, Q12) |
| **Grammar** | 5 câu (Q3, Q4, Q5, Q10, Q11) |
| **Listening** | 3 câu (Q13, Q14, Q15) |
| **Difficulty** | Easy (1-5), Medium (6-10), Hard (11-15) |
| **Format** | Multiple Choice (A, B, C, D) |

---

## 🚀 Use Cases

### 👨‍💻 Cho Developer
```
1. Chạy: insert_sample_questions.sql
2. Test API: GET /api/questions
3. Verify: Database có 15 câu không
```

### 👨‍🏫 Cho Teacher/Content Team
```
1. Mở: sample_questions.csv
2. Review & edit trong Excel
3. Re-export và import vào DB
```

### 📱 Cho Demo/Presentation
```
1. Mở: sample_questions_beautiful.html
2. Ctrl+F11 (full screen)
3. Demo với audience
```

### 🎓 Cho Student
```
1. In: sample_questions_beautiful.html (as PDF)
2. Làm bài tập
3. Kiểm tra đáp án
```

---

## 📚 Nội dung mẫu

### Question 1 - Reading
```
Passage: The global market for renewable energy has expanded significantly...
Question: Which of the following best describes the main idea?
Options: A | B | [*] C (Renewable energy has become competitive) | D
Skill: READING
```

### Question 4 - Grammar
```
Question: The manager ___ aware that the project deadline...
Options: [*] A (isn't) | B | C | D
Skill: GRAMMAR
```

### Question 13 - Listening
```
Audio Transcript: Hello everyone, our annual conference will be...
Question: What is the speaker's main purpose?
Options: A | [*] B (To announce conference and provide registration) | C | D
Skill: LISTENING
```

---

## 🔧 Hướng dẫn chi tiết

### 📖 Bạn muốn...

| Nhu cầu | Làm thế nào |
|--------|-----------|
| **Xem nhanh** | Mở `sample_questions_formatted.txt` |
| **In giấy** | Mở `sample_questions_beautiful.html` + Ctrl+P |
| **Edit câu hỏi** | Edit `sample_questions_formatted.txt` |
| **Quản lý Excel** | Mở `sample_questions.csv` với Excel |
| **Import ngay lập tức** | Chạy `insert_sample_questions.sql` |
| **Import qua API** | POST `sample_questions.json` |

---

## ✅ Checklist

- [x] Tạo 15 câu hỏi mẫu
- [x] Phân bố đều (Reading, Vocabulary, Grammar, Listening)
- [x] Tạo multiple format (.txt, .html, .json, .csv, .sql)
- [x] Viết hướng dẫn sử dụng chi tiết
- [x] Sẵn sàng để import vào database
- [ ] Bạn: Review & modify (nếu cần)
- [ ] Bạn: Import vào database
- [ ] Bạn: Test trong ứng dụng

---

## 🎁 Bonus Files

Ngoài câu hỏi, bạn cũng có các file hướng dẫn:

```
SAMPLE_QUESTIONS_GUIDE.md        - Guide chi tiết (3 cách import)
QUICK_START_SAMPLE_QUESTIONS.md  - Quick start (cách nhanh nhất)
HOW_TO_USE_SAMPLE_QUESTIONS.md   - Workflow & tips
FILE_SUMMARY.txt                 - Tóm tắt file
README_SAMPLE_QUESTIONS.md       - File này
```

---

## 💡 Tips & Tricks

### Tip 1: Tìm kiếm nhanh
```bash
# Mở terminal
grep -n "VOCABULARY" sample_questions_formatted.txt
# Result: Hiển thị toàn bộ câu vocabulary
```

### Tip 2: Convert sang định dạng khác
```bash
# CSV → JSON: Dùng online tool (convertcsv.com)
# HTML → PDF: Chrome/Firefox Ctrl+P → Save as PDF
# TXT → DOCX: Copy + Paste vào Word
```

### Tip 3: Batch edit
```bash
# Muốn thay đổi tất cả "renewable" thành "sustainable"?
# Dùng Find & Replace (Ctrl+H) trong text editor
```

---

## 🚀 Tiếp theo

### Phase 1: Import & Test (1-2 giờ)
- [ ] Import 15 câu vào database
- [ ] Test API: GET /api/questions
- [ ] Verify trong admin UI

### Phase 2: Create More Questions (1-2 tuần)
- [ ] Tạo thêm 50-100 câu
- [ ] Phân bố đều 4 skill types
- [ ] Vary difficulty levels

### Phase 3: Create Test Exams (3-5 ngày)
- [ ] Tạo 3-5 exam mẫu (100 câu mỗi cái)
- [ ] Test from UI
- [ ] Verify grading system

### Phase 4: Test Adaptive Learning (1 tuần)
- [ ] Take sample exams
- [ ] Verify weak skill detection
- [ ] Check adaptive exercise generation
- [ ] Review feedback accuracy

---

## ❓ FAQ

**Q: Đáp án đúng đánh dấu như thế nào?**
A: Dùng `[*]` phía trước. Ví dụ: `[*] C. Correct answer`

**Q: Tôi muốn chỉnh sửa câu hỏi?**
A: Sửa file `sample_questions_formatted.txt` rồi update database

**Q: Email admin là gì?**
A: Là email mà bạn đăng ký khi khởi tạo ứng dụng (thường là `admin@example.com`)

**Q: Cái nào là cách nhanh nhất?**
A: `insert_sample_questions.sql` - chỉ cần 2 câu lệnh SQL

**Q: File nào để in giấy đẹp nhất?**
A: `sample_questions_beautiful.html` - có màu sắc và formatting

---

## 📞 Support

Nếu gặp vấn đề:

1. **Xem hướng dẫn chi tiết:** `HOW_TO_USE_SAMPLE_QUESTIONS.md`
2. **Xem quick start:** `QUICK_START_SAMPLE_QUESTIONS.md`
3. **Xem danh sách file:** `FILE_SUMMARY.txt`

---

## 📝 License & Credits

- **Created:** December 27, 2025
- **Format:** 15 Multiple Choice Questions
- **Purpose:** TOEIC MVP - Sample Data & Testing
- **Language:** English (TOEIC format) + Vietnamese (instructions)

---

## 🎯 Next Steps

```
1. ⭐ BƯỚC 1: Đọc FILE_SUMMARY.txt (tóm tắt 1 trang)
2. 🚀 BƯỚC 2: Chọn cách import phù hợp
3. 📦 BƯỚC 3: Import 15 câu vào database
4. ✅ BƯỚC 4: Test trong ứng dụng
5. 📈 BƯỚC 5: Tạo thêm câu hỏi
```

---

**Happy Learning! 🎓✨**

---

*For more information, see other documentation files in this package.*
