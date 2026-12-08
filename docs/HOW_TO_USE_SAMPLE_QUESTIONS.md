# 📝 HƯỚNG DẪN SỬ DỤNG CÁC FILE CÂU HỎI MẪU

## 📂 Các file được tạo:

### 1. **sample_questions_formatted.txt** ✨ (Khuyên dùng)
- **Format:** Plain text dễ đọc
- **Cách mở:** Notepad, VS Code, Word
- **Ưu điểm:** Dễ copy/paste, format rõ ràng [*] = đáp án đúng
- **Sử dụng:** Xem nhanh, in ấn đơn giản

### 2. **sample_questions_beautiful.html** 🎨 (Đẹp nhất)
- **Format:** HTML với CSS styling
- **Cách mở:** Bất kỳ trình duyệt nào (Chrome, Firefox, Edge)
- **Ưu điểm:** 
  - Đẹp, dễ đọc
  - Có thể in ra PDF đẹp
  - Có màu sắc, phân chia rõ ràng
  - Responsive trên mọi thiết bị
- **Sử dụng:** 
  1. Download file
  2. Double-click để mở với trình duyệt
  3. Ctrl+P để in hoặc save as PDF

### 3. **sample_questions.json**
- **Format:** JSON (dành cho API)
- **Cách sử dụng:** Import qua API batch-create
- **Ưu điểm:** Cấu trúc cho lập trình

### 4. **sample_questions.csv**
- **Format:** CSV (Excel format)
- **Cách mở:** Excel, Google Sheets
- **Ưu điểm:** Dễ chỉnh sửa, quản lý dữ liệu

### 5. **insert_sample_questions.sql**
- **Format:** SQL script
- **Cách sử dụng:** Chạy trong MySQL để insert trực tiếp

---

## 🚀 CÁCH SỬ DỤNG NHANH NHẤT

### Cách 1: Xem và In trực tiếp (Dành cho presentation)
```
1. Mở file: sample_questions_beautiful.html
2. Ctrl+P hoặc Print (để in/save as PDF)
3. Xong!
```

### Cách 2: Copy nội dung (Dành cho Word/Document)
```
1. Mở file: sample_questions_formatted.txt
2. Ctrl+A để select all
3. Ctrl+C để copy
4. Paste vào Word/Google Docs
5. Định dạng lại nếu cần
```

### Cách 3: Import vào database
```
Option A - SQL:
  1. Mở MySQL Workbench
  2. Chạy file: insert_sample_questions.sql
  3. Done!

Option B - API:
  1. Copy nội dung sample_questions.json
  2. POST to /api/questions/batch-create
  3. Done!
```

---

## 📋 CHI TIẾT NỘI DUNG

### Số lượng câu hỏi: 15
- **READING:** 3 câu (Q1, Q7, Q9)
- **VOCABULARY:** 4 câu (Q2, Q6, Q8, Q12)
- **GRAMMAR:** 5 câu (Q3, Q4, Q5, Q10, Q11)
- **LISTENING:** 3 câu (Q13, Q14, Q15)

### Mức độ khó:
- **Dễ:** Q1-Q5
- **Trung bình:** Q6-Q10
- **Khó:** Q11-Q15

### Định dạng câu hỏi:
```
Question X
SKILL TYPE

[Passage nếu có]

Câu hỏi?
A. Đáp án A
B. Đáp án B
[*] C. Đáp án C (dấu [*] = đúng)
D. Đáp án D

Explanation: Giải thích chi tiết
Skill Type: READING|VOCABULARY|GRAMMAR|LISTENING
```

---

## 💡 HƯỚNG DẪN TỪ NGẠI

### "Tôi muốn in ra giấy, file nào tốt nhất?"
→ Dùng **sample_questions_beautiful.html**
   - Mở với browser → Ctrl+P → Print as PDF
   - Kết quả: Đẹp, có màu sắc, dễ đọc

### "Tôi muốn edit/chỉnh sửa câu hỏi"
→ Dùng **sample_questions_formatted.txt**
   - Mở với Notepad/VS Code
   - Chỉnh sửa dễ dàng
   - Lưu file

### "Tôi muốn thêm vào spreadsheet/Excel"
→ Dùng **sample_questions.csv**
   - Mở với Excel
   - Chỉnh sửa trong Excel
   - Lưu lại

### "Tôi muốn import vào database ngay lập tức"
→ Dùng **insert_sample_questions.sql**
   1. Đổi email admin
   2. Chạy script trong MySQL
   3. Done!

### "Tôi muốn dùng API để import"
→ Dùng **sample_questions.json**
   1. Copy nội dung JSON
   2. POST to /api/questions/batch-create
   3. Done!

---

## 🎯 WORKFLOW KHUYẾN NGHỊ

### Cho Presentation/Demo:
```
1. Mở sample_questions_beautiful.html
2. Mở Developer Tools (F12) → Tắt (để không thấy code)
3. Full screen để display cho audience
4. Hoặc print as PDF để trình bày
```

### Cho Nhập vào Database:
```
Option A - Nhanh nhất:
  1. Mở insert_sample_questions.sql
  2. Đổi email admin
  3. Chạy trong MySQL → Done!

Option B - Safer:
  1. Mở sample_questions_formatted.txt
  2. Review từng câu hỏi
  3. Copy vào file riêng hoặc database
```

### Cho Chỉnh Sửa/Quản Lý:
```
1. Mở sample_questions.csv với Excel
2. Chỉnh sửa các cột:
   - number: Số câu hỏi
   - text: Nội dung câu hỏi
   - passage: Đoạn văn (nếu có)
   - skillType: READING/VOCABULARY/GRAMMAR/LISTENING
   - option_a/b/c/d: Các đáp án
   - correctAnswer: A/B/C/D
   - explanation: Giải thích
3. Lưu lại
4. Re-generate SQL hoặc JSON
```

---

## 🔍 CÁCH CONVERT GIỮA CÁC FORMAT

### Từ .txt → .docx (Word)
```
1. Mở sample_questions_formatted.txt
2. Ctrl+A → Copy
3. Mở Word
4. Paste
5. Định dạng (Font, Size, Color)
6. Save as .docx
```

### Từ .html → .pdf
```
1. Mở sample_questions_beautiful.html với browser
2. Ctrl+P
3. Chọn "Save as PDF"
4. Chọn nơi lưu
5. Done!
```

### Từ .csv → .json
```
Sử dụng online tools:
- convertcsv.com
- Hoặc tự viết Python script
```

---

## ⚠️ IMPORTANT NOTES

1. **Đáp án đúng:** Được đánh dấu với `[*]` ở đầu dòng
   ```
   [*] A. Đáp án đúng
   ```

2. **Email admin:** Nếu dùng SQL, nhớ update email admin của bạn:
   ```sql
   WHERE email = 'YOUR_ADMIN_EMAIL@example.com'
   ```

3. **Encoding:** Các file đều là UTF-8, hỗ trợ tiếng Việt

4. **Passage:** Được đánh dấu với `Doan_van:` hoặc `Passage:` để dễ tìm

---

## 📊 QUICK REFERENCE

| File | Format | Best For | Edit? | Import? |
|------|--------|----------|-------|---------|
| sample_questions_formatted.txt | Text | Viewing, editing | ✅ | ❌ |
| sample_questions_beautiful.html | HTML | Presentation, printing | ⚠️ | ❌ |
| sample_questions.json | JSON | API import | ⚠️ | ✅ |
| sample_questions.csv | Excel | Spreadsheet management | ✅ | ❌ |
| insert_sample_questions.sql | SQL | Direct DB insert | ⚠️ | ✅ |

---

## 🎓 HƯỚNG DẪN CHO NGƯỜI DÙNG

Nếu bạn muốn chia sẻ với người khác:

### Cho Admin/Developer:
- Chia sẻ: `insert_sample_questions.sql` + hướng dẫn
- Hoặc: `sample_questions.json` + API endpoint

### Cho Teachers/Content Team:
- Chia sẻ: `sample_questions.csv` (để họ review + edit)
- Hoặc: `sample_questions_beautiful.html` (để xem trước)

### Cho Students:
- Chia sẻ: `sample_questions_beautiful.html` (để học)
- Hoặc: In PDF từ file HTML (để study offline)

---

## 🚀 TIẾP THEO

1. **Review câu hỏi:** Mở sample_questions_beautiful.html để xem
2. **Chỉnh sửa (nếu cần):** Dùng sample_questions_formatted.txt
3. **Import vào DB:** Dùng insert_sample_questions.sql
4. **Test:** Truy cập /api/questions để xác nhận
5. **Tạo thêm:** Dùng template để tạo 50+ câu khác

---

**Chọn file phù hợp với nhu cầu của bạn! 🎯**
