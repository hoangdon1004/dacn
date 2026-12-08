# 🔄 TOEIC MVP - WORKFLOW & FLOW DIAGRAMS

## 📋 Mục lục
1. [Authentication Flow](#1-authentication-flow---đăng-nhập--đăng-ký)
2. [Exam Taking Flow](#2-exam-taking-flow---làm-bài-thi)
3. [Adaptive Learning Flow](#3-adaptive-learning-flow---bài-tập-thích-ứng)
4. [Question Management Flow](#4-question-management-flow---quản-lý-câu-hỏi)
5. [Admin Dashboard Flow](#5-admin-dashboard-flow---bảng-quản-lý)
6. [Progress Tracking Flow](#6-progress-tracking-flow---theo-dõi-tiến-độ)

---

## 1. Authentication Flow - Đăng Nhập & Đăng Ký

**📁 Files thực hiện:**
- `src/main/java/com/project/toeicmvp/controller/AuthController.java` - Xử lý đăng nhập/đăng ký
- `src/main/java/com/project/toeicmvp/config/SecurityConfig.java` - Cấu hình Spring Security
- `src/main/java/com/project/toeicmvp/service/UserService.java` - Logic xử lý người dùng
- `src/main/java/com/project/toeicmvp/repository/UserRepository.java` - Truy vấn database
- `src/main/java/com/project/toeicmvp/entity/User.java` - Entity người dùng
- `src/main/resources/templates/auth/login.html` - Form đăng nhập
- `src/main/resources/templates/auth/register.html` - Form đăng ký

```
┌─────────────────────────────────────────────────────────────────┐
│                    USER AUTHENTICATION FLOW                      │
└─────────────────────────────────────────────────────────────────┘

START
  │
  ├──→ [User Access /login]
  │
  ├──→ [Login Form Page]
  │     └─ Email input
  │     └─ Password input
  │
  ├──→ [User Submits Credentials]
  │     │
  │     └──→ [Spring Security Intercepts]
  │           │
  │           ├─→ [Find User by Email]
  │           │    │
  │           │    ├─ User exists? YES → Continue
  │           │    └─ User exists? NO  → Error: "User not found"
  │           │
  │           ├─→ [Validate Password]
  │           │    │
  │           │    ├─ Password correct? YES → Continue
  │           │    └─ Password correct? NO  → Error: "Invalid password"
  │           │
  │           ├─→ [Load User Role (Admin/User)]
  │           │
  │           ├─→ [Create Session/Token]
  │           │
  │           └──→ [Redirect based on Role]
  │                 │
  │                 ├─ ADMIN   → /admin/dashboard
  │                 └─ USER    → /dashboard
  │
  └──→ END (Logged In ✓)

NEW USER REGISTRATION:
  │
  ├──→ [User clicks "Sign Up"]
  │
  ├──→ [Registration Form]
  │     └─ Email input
  │     └─ Full Name input
  │     └─ Password input
  │
  ├──→ [User Submits Form]
  │     │
  │     └──→ [UserService.registerUser()]
  │           │
  │           ├─→ [Check email duplicate]
  │           │    ├─ Email exists? YES → Error: "Email already exists"
  │           │    └─ Email exists? NO  → Continue
  │           │
  │           ├─→ [Validate password strength]
  │           │    ├─ Valid? YES → Continue
  │           │    └─ Valid? NO  → Error: "Password too weak"
  │           │
  │           ├─→ [Hash password with BCrypt]
  │           │
  │           ├─→ [Create User entity]
  │           │     └─ email
  │           │     └─ passwordHash
  │           │     └─ fullName
  │           │     └─ role = USER
  │           │     └─ createdAt = NOW()
  │           │
  │           ├─→ [Save to Database]
  │           │
  │           └──→ [Redirect to Login]
  │
  └──→ END (Registration Complete ✓)
```

---

## 2. Exam Taking Flow - Làm Bài Thi

**📁 Files thực hiện:**
- `src/main/java/com/project/toeicmvp/controller/ExamController.java` - API endpoints cho bài thi
- `src/main/java/com/project/toeicmvp/service/ExamService.java` - Logic xử lý bài thi
- `src/main/java/com/project/toeicmvp/service/impl/ExamServiceImpl.java` - Implement ExamService
- `src/main/java/com/project/toeicmvp/repository/ExamRepository.java` - Truy vấn Exam
- `src/main/java/com/project/toeicmvp/repository/QuestionRepository.java` - Lấy câu hỏi ngẫu nhiên
- `src/main/java/com/project/toeicmvp/repository/ExamAnswerRepository.java` - Lưu câu trả lời
- `src/main/java/com/project/toeicmvp/entity/Exam.java` - Entity bài thi
- `src/main/java/com/project/toeicmvp/entity/ExamAnswer.java` - Entity câu trả lời
- `src/main/resources/templates/exam/start.html` - Màn hình bắt đầu
- `src/main/resources/templates/exam/take_exam.html` - Giao diện làm bài thi
- `src/main/resources/templates/exam/result.html` - Hiển thị kết quả

```
┌─────────────────────────────────────────────────────────────────┐
│                    EXAM TAKING FLOW                              │
└─────────────────────────────────────────────────────────────────┘

USER STARTS EXAM:
  │
  ├──→ [User clicks "Start Exam"]
  │
  ├──→ [ExamController.startExam()]
  │     │
  │     ├─→ [Get current user (authenticated)]
  │     │
  │     ├─→ [ExamService.selectRandomQuestions(100)]
  │     │     └─ Query: SELECT * FROM questions ORDER BY RAND() LIMIT 100
  │     │     └─ Return: List of 100 questions
  │     │
  │     ├─→ [Create Exam entity]
  │     │     ├─ exam_id (auto-generated)
  │     │     ├─ user_id
  │     │     ├─ total_score = 0 (not yet graded)
  │     │     ├─ status = "IN_PROGRESS"
  │     │     ├─ created_at = NOW()
  │     │     └─ duration = 180 minutes
  │     │
  │     ├─→ [Save Exam to Database]
  │     │
  │     └──→ [Return exam_id and questions to frontend]
  │
  ├──→ [Display Exam UI]
  │     ├─ Question 1 of 100
  │     ├─ Reading/Listening content
  │     ├─ 4 options (A, B, C, D)
  │     ├─ Timer (3 hours)
  │     └─ Navigation buttons (Previous/Next/Submit)
  │
  ANSWERING QUESTIONS:
  │
  ├──→ [User selects option for each question]
  │     └─ Client stores: {questionId: "A", ...}
  │
  ├──→ [User clicks Next/Previous]
  │     └─ No server call, just UI navigation
  │
  ├──→ [Timer countdown in real-time]
  │     └─ If time up → Auto-submit
  │
  SUBMITTING EXAM:
  │
  ├──→ [User clicks "Submit Exam" or time runs out]
  │
  ├──→ [POST /api/exam/submit with answers]
  │     │
  │     └──→ [ExamController.submitExam()]
  │           │
  │           ├─→ [ExamService.gradeExam(examId, answers)]
  │           │     │
  │           │     ├─→ [Loop through each answer]
  │           │     │     │
  │           │     │     ├─ Get correct_option from database
  │           │     │     ├─ Compare with user answer
  │           │     │     ├─ If match → totalCorrect++
  │           │     │     │
  │           │     │     └─→ [Create ExamAnswer record]
  │           │     │           ├─ exam_id
  │           │     │           ├─ question_id
  │           │     │           ├─ user_answer
  │           │     │           ├─ is_correct (TRUE/FALSE)
  │           │     │           └─ timestamp
  │           │     │
  │           │     ├─→ [Calculate score]
  │           │     │     └─ totalScore = (totalCorrect / 100) * 990 + 10
  │           │     │
  │           │     ├─→ [Update Exam]
  │           │     │     ├─ total_score = calculated score
  │           │     │     └─ status = "COMPLETED"
  │           │     │
  │           │     └─→ [Update user skills based on answers]
  │           │           └─ By analyzing wrong questions
  │           │
  │           └──→ [Return ExamResult]
  │
  ├──→ [Display Results Page]
  │     ├─ Total Score (e.g., 750/990)
  │     ├─ Breakdown by Part:
  │     │  ├─ Listening: 450/495
  │     │  └─ Reading: 300/495
  │     ├─ Breakdown by Skill:
  │     │  ├─ Grammar: 80% accuracy
  │     │  ├─ Vocabulary: 75% accuracy
  │     │  ├─ Reading Comp: 70% accuracy
  │     │  └─ Listening: 65% accuracy
  │     ├─ Questions to Review:
  │     │  └─ Top 5 wrong answers with explanations
  │     └─ Action buttons:
  │        ├─ View Details
  │        ├─ Retake Exam
  │        └─ Back to Dashboard
  │
  └──→ END (Exam Complete ✓)
```

---

## 3. Adaptive Learning Flow - Bài Tập Thích Ứng

**📁 Files thực hiện:**
- `src/main/java/com/project/toeicmvp/controller/AdaptiveController.java` - API endpoints cho adaptive learning
- `src/main/java/com/project/toeicmvp/service/AdaptiveService.java` - Interface cho adaptive learning
- `src/main/java/com/project/toeicmvp/service/impl/AdaptiveServiceImpl.java` - Logic phân tích điểm yếu & tạo bài tập
- `src/main/java/com/project/toeicmvp/repository/AdaptiveExerciseRepository.java` - Truy vấn adaptive exercises
- `src/main/java/com/project/toeicmvp/repository/ExamAnswerRepository.java` - Phân tích lỗi trước đó (⚠️ N+1 problem)
- `src/main/java/com/project/toeicmvp/entity/AdaptiveExercise.java` - Entity bài tập thích ứng
- `src/main/java/com/project/toeicmvp/entity/AdaptiveAnswer.java` - Entity câu trả lời adaptive
- `src/main/resources/templates/adaptive/exercise.html` - Giao diện làm bài tập

⚠️ **Issues cần fix:**
- Line 45-80: `createAdaptiveExercise()` không persist question-exercise relationship
- Line 90-157: `submitAdaptiveExercise()` không validate question IDs
- Line 172-185: `convertToQuestionDTO()` reveals correctOption (security leak)

```
┌─────────────────────────────────────────────────────────────────┐
│              ADAPTIVE LEARNING SYSTEM FLOW                        │
└─────────────────────────────────────────────────────────────────┘

ANALYZE WEAK SKILLS:
  │
  ├──→ [User starts Adaptive Exercise]
  │
  ├──→ [POST /api/adaptive/start]
  │
  ├──→ [AdaptiveService.createAdaptiveExercise(user)]
  │     │
  │     ├─→ [Query: Find all past exams by user]
  │     │
  │     ├─→ [Query: Find wrong answers grouped by skill]
  │     │     │
  │     │     ├─ Grammar: 12 wrong answers
  │     │     ├─ Vocabulary: 8 wrong answers
  │     │     ├─ Reading: 5 wrong answers
  │     │     └─ Listening: 15 wrong answers ← WEAKEST
  │     │
  │     ├─→ [Select weak skill as PRIMARY]
  │     │     └─ Listening (most errors)
  │     │
  │     ├─→ [Build question bank]
  │     │     │
  │     │     ├─ 70% from weak skill:
  │     │     │   └─ SELECT * FROM questions 
  │     │     │       WHERE skill_type = 'LISTENING'
  │     │     │       ORDER BY RAND() LIMIT 14
  │     │     │
  │     │     ├─ 30% random from all skills:
  │     │     │   └─ SELECT * FROM questions 
  │     │     │       ORDER BY RAND() LIMIT 6
  │     │     │
  │     │     └─ Total: 20 questions
  │     │
  │     ├─→ [Create AdaptiveExercise]
  │     │     ├─ exercise_id (auto-generated)
  │     │     ├─ user_id
  │     │     ├─ total_score = 0 (not yet graded)
  │     │     ├─ status = "IN_PROGRESS"
  │     │     └─ created_at = NOW()
  │     │
  │     └──→ [Return 20 questions to frontend]
  │
  TAKING ADAPTIVE EXERCISE:
  │
  ├──→ [Display 20 questions]
  │     └─ Mix: 14 Listening + 6 random
  │     └─ User doesn't know the ratio
  │
  ├──→ [User answers questions]
  │     └─ Instant feedback after each question:
  │        ├─ Correct ✓ (Green) + Correct answer shown
  │        ├─ Wrong ✗ (Red) + Correct answer + Explanation
  │        └─ Move to next question
  │
  GRADING & FEEDBACK:
  │
  ├──→ [POST /api/adaptive/submit with answers]
  │
  ├──→ [AdaptiveService.submitAdaptiveExercise()]
  │     │
  │     ├─→ [Loop through answers]
  │     │     ├─ Compare user_answer with correct_option
  │     │     ├─ Count correct answers
  │     │     │
  │     │     └─→ [Create AdaptiveAnswer records]
  │     │           ├─ exercise_id
  │     │           ├─ question_id
  │     │           ├─ selected_option (user's answer)
  │     │           ├─ is_correct (TRUE/FALSE)
  │     │           └─ explanation (auto-populated)
  │     │
  │     ├─→ [Calculate accuracy]
  │     │     └─ accuracy = (totalCorrect / 20) * 100
  │     │     └─ Example: 16/20 = 80% accuracy
  │     │
  │     ├─→ [Update Exam Score]
  │     │     └─ adaptive_exercise.total_score = 80
  │     │
  │     └──→ [Return results]
  │
  ├──→ [Display Adaptive Results]
  │     ├─ Accuracy: 80%
  │     ├─ Score: 16/20
  │     ├─ Breakdown by skill:
  │     │  ├─ Listening: 12/14 (86%)
  │     │  └─ Mixed: 4/6 (67%)
  │     ├─ Questions to review:
  │     │  └─ 4 wrong questions with explanations
  │     └─ Recommendation:
  │        ├─ Keep improving Listening
  │        └─ Next focus: Vocabulary
  │
  CONTINUOUS LEARNING:
  │
  ├──→ [System tracks progress]
  │     └─ Previous accuracy: 60%
  │     └─ Current accuracy: 80%
  │     └─ Improvement: +20% ✓
  │
  ├──→ [Next exercise will adjust]
  │     ├─ If accuracy > 80%:
  │     │   └─ Increase difficulty by adding harder questions
  │     ├─ If accuracy < 50%:
  │     │   └─ Decrease difficulty, focus on basics
  │     └─ If accuracy 50-80%:
  │         └─ Keep same difficulty, same skill focus
  │
  └──→ END (Exercise Complete, Learning Continues...)
```

---

## 4. Question Management Flow - Quản Lý Câu Hỏi

**📁 Files thực hiện:**
- `src/main/java/com/project/toeicmvp/controller/QuestionController.java` - API endpoints (GET/POST/PUT/DELETE)
- `src/main/java/com/project/toeicmvp/service/QuestionService.java` - Interface
- `src/main/java/com/project/toeicmvp/service/impl/QuestionServiceImpl.java` - Logic CRUD câu hỏi
- `src/main/java/com/project/toeicmvp/repository/QuestionRepository.java` - Truy vấn database
- `src/main/java/com/project/toeicmvp/entity/Question.java` - Entity câu hỏi
- `src/main/java/com/project/toeicmvp/dto/QuestionImportDto.java` - DTO cho import batch
- `src/main/java/com/project/toeicmvp/dto/QuestionDTO.java` - DTO cho API response
- `src/main/resources/templates/question/management.html` - Giao diện quản lý câu hỏi
- `src/main/resources/templates/admin/questions.html` - Admin dashboard câu hỏi

⚠️ **Issues cần fix:**
- Line 166-174: `updateQuestion()` không check permission (phải verify ownership)
- Line 176-184: `deleteQuestion()` không check role (phải là ADMIN)
- `getAllQuestions()` không filter by role (phải return only own questions for USER)

```
┌─────────────────────────────────────────────────────────────────┐
│              QUESTION MANAGEMENT FLOW                            │
└─────────────────────────────────────────────────────────────────┘

ADMIN CREATES SINGLE QUESTION:
  │
  ├──→ [Admin clicks "Create Question"]
  │
  ├──→ [Open Question Form]
  │     ├─ Content (text area)
  │     ├─ Passage (optional, text area)
  │     ├─ Skill Type dropdown (READING/VOCABULARY/GRAMMAR/LISTENING)
  │     ├─ Option A (input)
  │     ├─ Option B (input)
  │     ├─ Option C (input)
  │     ├─ Option D (input)
  │     ├─ Correct Answer dropdown (A/B/C/D)
  │     └─ Explanation (text area)
  │
  ├──→ [Admin fills form and submits]
  │
  ├──→ [POST /api/questions with form data]
  │
  ├──→ [QuestionController.createQuestion()]
  │     │
  │     └──→ [QuestionService.createQuestion(dto, user)]
  │           │
  │           ├─→ [Validate input]
  │           │     ├─ Content not empty? YES
  │           │     ├─ All options provided? YES
  │           │     ├─ Correct option is A/B/C/D? YES
  │           │     └─ Skill type valid? YES
  │           │
  │           ├─→ [Create Question entity]
  │           │     ├─ question_id (auto)
  │           │     ├─ content
  │           │     ├─ option_a, option_b, option_c, option_d
  │           │     ├─ correct_option
  │           │     ├─ skill_type
  │           │     ├─ explanation
  │           │     ├─ created_by = admin_id
  │           │     ├─ created_at = NOW()
  │           │     └─ is_deleted = FALSE
  │           │
  │           ├─→ [Save to Database]
  │           │
  │           └──→ [Return QuestionDTO]
  │
  ├──→ [Display success message]
  │
  └──→ [Question added to database ✓]


ADMIN UPLOADS BATCH QUESTIONS:
  │
  ├──→ [Admin clicks "Import Questions"]
  │
  ├──→ [Upload Form]
  │     └─ File input (JSON/CSV)
  │
  ├──→ [Admin selects file and uploads]
  │
  ├──→ [POST /api/questions/batch-create with file]
  │
  ├──→ [QuestionController.batchCreate()]
  │     │
  │     └──→ [QuestionService.createBatchQuestions(dtos)]
  │           │
  │           ├─→ [Loop through each question DTO]
  │           │     │
  │           │     ├─→ [For each question:]
  │           │     │     │
  │           │     │     ├─ Check if content already exists
  │           │     │     │  ├─ Exists? → SKIP (prevent duplicates)
  │           │     │     │  └─ Not exists? → Continue
  │           │     │     │
  │           │     │     ├─ Validate data
  │           │     │     │
  │           │     │     ├─ Create Question entity
  │           │     │     │
  │           │     │     └─ Add to questionsToSave list
  │           │     │
  │           │     └─→ [End loop]
  │           │
  │           ├─→ [Batch save all questions]
  │           │     └─ questionRepository.saveAll(questionsToSave)
  │           │
  │           └──→ [Return results]
  │                 ├─ "Imported 50 questions"
  │                 ├─ "Skipped 5 duplicates"
  │                 └─ List of imported question IDs
  │
  ├──→ [Display import summary]
  │
  └──→ [Batch import complete ✓]


ADMIN EDITS QUESTION:
  │
  ├──→ [Admin clicks "Edit" on a question]
  │
  ├──→ [Open Edit Form with existing data pre-filled]
  │
  ├──→ [Admin modifies fields]
  │
  ├──→ [PUT /api/questions/{id} with updated data]
  │
  ├──→ [QuestionController.updateQuestion()]
  │     │
  │     └──→ [QuestionService.updateQuestion(id, dto, user)]
  │           │
  │           ├─→ [Get question from DB]
  │           │     └─ Check if exists → Error if not
  │           │
  │           ├─→ [Check permission]
  │           │     ├─ Is user creator OR admin? YES
  │           │     └─ NO → Error: "No permission"
  │           │
  │           ├─→ [Update fields]
  │           │
  │           ├─→ [Save to Database]
  │           │
  │           └──→ [Return updated QuestionDTO]
  │
  └──→ [Update complete ✓]


ADMIN DELETES QUESTION:
  │
  ├──→ [Admin clicks "Delete" on a question]
  │
  ├──→ [Confirm dialog: "Are you sure?"]
  │
  ├──→ [Admin confirms]
  │
  ├──→ [DELETE /api/questions/{id}]
  │
  ├──→ [QuestionController.deleteQuestion()]
  │     │
  │     └──→ [QuestionService.deleteQuestion(id)]
  │           │
  │           ├─→ [Get question from DB]
  │           │
  │           ├─→ [Option A: Hard delete]
  │           │     └─ DELETE FROM questions WHERE question_id = ?
  │           │
  │           ├─→ [Option B: Soft delete]
  │           │     └─ UPDATE questions SET is_deleted = TRUE WHERE ?
  │           │
  │           └──→ [Delete complete]
  │
  └──→ [Question removed ✓]


TEACHER VIEWS QUESTIONS:
  │
  ├──→ [Teacher clicks "My Questions"]
  │
  ├──→ [GET /api/questions]
  │
  ├──→ [QuestionController.getAllQuestions()]
  │     │
  │     ├─→ [Check user role]
  │     │     ├─ ADMIN? → Return ALL questions
  │     │     └─ USER?  → Return only OWN questions
  │     │
  │     └──→ [Return list of QuestionDTOs]
  │
  ├──→ [Display table of questions]
  │     ├─ Content preview
  │     ├─ Skill type
  │     ├─ Created date
  │     ├─ Edit/Delete buttons
  │     └─ Filter by skill type
  │
  └──→ [Questions displayed ✓]
```

---

## 5. Admin Dashboard Flow - Bảng Quản Lý

**📁 Files thực hiện:**
- `src/main/java/com/project/toeicmvp/controller/AdminExamController.java` - API admin exam endpoints
- `src/main/java/com/project/toeicmvp/controller/AdminQuestionController.java` - API admin question endpoints
- `src/main/java/com/project/toeicmvp/service/AdminService.java` - Logic admin (nếu có)
- `src/main/java/com/project/toeicmvp/config/SecurityConfig.java` - Role-based authorization
- `src/main/java/com/project/toeicmvp/repository/ExamRepository.java` - Query exams
- `src/main/java/com/project/toeicmvp/repository/QuestionRepository.java` - Query questions
- `src/main/java/com/project/toeicmvp/repository/UserRepository.java` - Query users
- `src/main/resources/templates/admin/dashboard.html` - Dashboard chính
- `src/main/resources/templates/admin/exams.html` - Quản lý exams
- `src/main/resources/templates/admin/questions.html` - Quản lý questions

⚠️ **Issues cần fix:**
- `SecurityConfig` line 47-51: CSRF disabled cho /api/** (phải enable)
- `SecurityConfig` line 45-89: `/api/questions/**` missing @PreAuthorize
- Missing: `@EnableMethodSecurity(prePostEnabled = true)` in SecurityConfig

```
┌─────────────────────────────────────────────────────────────────┐
│              ADMIN DASHBOARD FLOW                                │
└─────────────────────────────────────────────────────────────────┘

ADMIN LOGS IN:
  │
  ├──→ [Admin enters email/password]
  │
  ├──→ [Spring Security validates]
  │     └─ Checks role = "ADMIN"
  │
  ├──→ [Redirect to /admin/dashboard]
  │
  ├──→ [Load Dashboard Data]
  │     │
  │     ├─→ [GET /api/admin/stats]
  │     │     ├─ Total users
  │     │     ├─ Total questions
  │     │     ├─ Total exams
  │     │     ├─ Average score
  │     │     ├─ Most popular questions
  │     │     └─ Weak skills across all users
  │     │
  │     ├─→ [GET /api/admin/exams]
  │     │     └─ List all exams with pagination
  │     │
  │     ├─→ [GET /api/admin/users]
  │     │     └─ List all users
  │     │
  │     └─→ [GET /api/admin/questions]
  │           └─ List all questions
  │
  ├──→ [Display Dashboard]
  │     │
  │     ├─ Statistics Panel:
  │     │  ├─ 150 Total Users
  │     │  ├─ 500+ Questions
  │     │  ├─ 1,200 Exams Taken
  │     │  └─ Average Score: 650/990
  │     │
  │     ├─ User Management:
  │     │  ├─ Search users
  │     │  ├─ View user details
  │     │  ├─ View user exam history
  │     │  ├─ View user progress
  │     │  └─ Deactivate user
  │     │
  │     ├─ Question Management:
  │     │  ├─ View all questions
  │     │  ├─ Create new question
  │     │  ├─ Import batch questions
  │     │  ├─ Edit question
  │     │  ├─ Delete question
  │     │  └─ Filter by skill type
  │     │
  │     ├─ Exam Management:
  │     │  ├─ View all exams
  │     │  ├─ View exam details
  │     │  ├─ Create exam template
  │     │  ├─ View exam statistics
  │     │  └─ Export results
  │     │
  │     ├─ Analytics & Reports:
  │     │  ├─ Popular questions (most attempted)
  │     │  ├─ Difficult questions (lowest accuracy)
  │     │  ├─ Skill distribution
  │     │  ├─ Learning trends
  │     │  └─ Export reports to PDF
  │     │
  │     └─ System Settings:
  │        ├─ Configure adaptive learning rules
  │        ├─ Set question difficulty levels
  │        ├─ Manage skill categories
  │        └─ System logs
  │
  └──→ [Dashboard ready ✓]


ADMIN SEARCHES EXAMS:
  │
  ├──→ [Admin enters search term (user email)]
  │
  ├──→ [GET /api/admin/exams/search?keyword=user@example.com]
  │
  ├──→ [AdminExamController.searchExams()]
  │     │
  │     └──→ [Query database]
  │           └─ SELECT * FROM exams 
  │              WHERE user.email LIKE '%user@example.com%'
  │
  ├──→ [Display filtered results]
  │     └─ Show all exams by that user
  │
  └──→ [Search complete ✓]


ADMIN VIEWS EXAM DETAILS:
  │
  ├──→ [Admin clicks on an exam]
  │
  ├──→ [GET /api/admin/exams/{examId}]
  │
  ├──→ [Display exam details]
  │     ├─ User info
  │     ├─ Total score
  │     ├─ Time taken
  │     ├─ Date taken
  │     ├─ Breakdown by skill
  │     ├─ All questions with user answers
  │     ├─ Correct/Wrong status for each
  │     └─ Explanations for wrong answers
  │
  └──→ [Admin can export this as PDF report ✓]
```

---

## 6. Progress Tracking Flow - Theo Dõi Tiến Độ

**📁 Files thực hiện:**
- `src/main/java/com/project/toeicmvp/controller/ProgressController.java` - API progress endpoints
- `src/main/java/com/project/toeicmvp/service/ProgressService.java` - Logic tính toán tiến độ
- `src/main/java/com/project/toeicmvp/service/impl/ProgressServiceImpl.java` - Implement ProgressService
- `src/main/java/com/project/toeicmvp/repository/ExamRepository.java` - Query exams by user
- `src/main/java/com/project/toeicmvp/repository/ExamAnswerRepository.java` - Phân tích lỗi (⚠️ N+1 problem)
- `src/main/java/com/project/toeicmvp/entity/Exam.java` - Entity exam
- `src/main/java/com/project/toeicmvp/dto/ProgressDTO.java` - DTO progress data
- `src/main/resources/templates/user/progress.html` - Trang progress
- `src/main/resources/templates/exam/history.html` - Lịch sử thi
- `src/main/resources/js/dashboard.js` - Chart/visualization JavaScript

⚠️ **Performance Issues:**
- `ExamAnswerRepository` N+1 query: Lazy loading User, Question relationships
- `GroupBy` query không optimize

```
┌─────────────────────────────────────────────────────────────────┐
│              PROGRESS TRACKING FLOW                              │
└─────────────────────────────────────────────────────────────────┘

USER VIEWS PROGRESS:
  │
  ├──→ [User clicks "Progress" in menu]
  │
  ├──→ [GET /api/progress/dashboard]
  │
  ├──→ [ProgressService.getProgressDashboard(user)]
  │     │
  │     ├─→ [Get all exams by user]
  │     │     └─ Query exams ordered by date DESC
  │     │
  │     ├─→ [Calculate statistics]
  │     │     ├─ Total exams taken: 10
  │     │     ├─ Average score: 680/990
  │     │     ├─ Highest score: 750
  │     │     ├─ Lowest score: 600
  │     │     ├─ Best skill: Grammar (85%)
  │     │     └─ Weakest skill: Listening (65%)
  │     │
  │     ├─→ [Analyze skill progression]
  │     │     │
  │     │     ├─ Query wrong answers grouped by skill
  │     │     │   └─ READING: 20 wrong
  │     │     │   └─ VOCABULARY: 15 wrong
  │     │     │   └─ GRAMMAR: 8 wrong
  │     │     │   └─ LISTENING: 30 wrong
  │     │     │
  │     │     ├─ Calculate accuracy per skill
  │     │     │   └─ READING: 80%
  │     │     │   └─ VOCABULARY: 85%
  │     │     │   └─ GRAMMAR: 92%
  │     │     │   └─ LISTENING: 70%
  │     │     │
  │     │     └─ Trend (comparing last 3 exams)
  │     │         └─ READING: -2% (declining)
  │     │         └─ VOCABULARY: +5% (improving)
  │     │         └─ GRAMMAR: +1% (stable)
  │     │         └─ LISTENING: +10% (improving!) ✓
  │     │
  │     ├─→ [Get adaptive exercise stats]
  │     │     ├─ Completed exercises: 25
  │     │     ├─ Average accuracy: 76%
  │     │     └─ Last exercise: 2 days ago
  │     │
  │     └──→ [Return complete progress data]
  │
  ├──→ [Display Progress Dashboard]
  │     │
  │     ├─ Overall Statistics:
  │     │  ├─ Total Exams: 10
  │     │  ├─ Average Score: 680/990
  │     │  ├─ Best Score: 750
  │     │  └─ Days Studied: 45
  │     │
  │     ├─ Score Trend Chart:
  │     │  └─ Line chart showing scores over time
  │     │     ├─ X-axis: Dates
  │     │     ├─ Y-axis: Scores
  │     │     └─ Trend line: ↗ Improving
  │     │
  │     ├─ Skill Breakdown:
  │     │  ├─ ████████░░ GRAMMAR: 92%
  │     │  ├─ ████████░░ VOCABULARY: 85%
  │     │  ├─ ████████░░ READING: 80%
  │     │  └─ ███████░░░ LISTENING: 70%
  │     │
  │     ├─ Weak Areas:
  │     │  ├─ LISTENING: 70% (focus here)
  │     │  └─ Recommendation: Do 10 more listening exercises
  │     │
  │     ├─ Recent Exams:
  │     │  ├─ Dec 25: 720/990 (Listening: 340, Reading: 380)
  │     │  ├─ Dec 22: 700/990 (Listening: 320, Reading: 380)
  │     │  └─ Dec 20: 680/990 (Listening: 300, Reading: 380)
  │     │
  │     └─ Goals & Milestones:
  │        ├─ Target: 800/990 (Next milestone)
  │        ├─ Progress: 680/800 (85%)
  │        ├─ Estimated: 15 days
  │        └─ Action: Continue daily practice
  │
  └──→ [Progress dashboard displayed ✓]


USER REVIEWS EXAM HISTORY:
  │
  ├──→ [User clicks "View History"]
  │
  ├──→ [GET /api/exam/history]
  │
  ├──→ [Display exam list]
  │     ├─ Date | Score | Listening | Reading | Status
  │     ├─ 2025-12-25 | 720 | 340 | 380 | Completed ✓
  │     ├─ 2025-12-22 | 700 | 320 | 380 | Completed ✓
  │     ├─ 2025-12-20 | 680 | 300 | 380 | Completed ✓
  │     └─ More...
  │
  ├──→ [User clicks on an exam]
  │
  ├──→ [GET /api/exam/{examId}/details]
  │
  ├──→ [Display exam details page]
  │     ├─ Score: 720/990
  │     ├─ Listening: 340/495
  │     ├─ Reading: 380/495
  │     ├─ Questions answered:
  │     │  ├─ Q1: ✓ Correct (Answer: C)
  │     │  ├─ Q2: ✗ Wrong (Your: A, Correct: B)
  │     │  ├─ Q3: ✓ Correct (Answer: D)
  │     │  └─ ... (all 100 questions)
  │     ├─ Wrong questions with explanations
  │     └─ Action buttons:
  │        ├─ Compare with previous exam
  │        ├─ Export as PDF
  │        └─ Retake this exam
  │
  └──→ [Review complete ✓]


SYSTEM UPDATES PROGRESS PERIODICALLY:
  │
  ├──→ [Every time user completes an exam/exercise]
  │
  ├──→ [Trigger: Update progress analytics]
  │     │
  │     ├─→ [Recalculate all statistics]
  │     ├─→ [Update skill accuracy]
  │     ├─→ [Check if goals achieved]
  │     ├─→ [Generate insights]
  │     └─→ [Suggest next actions]
  │
  └──→ [Next time user views progress, data is current ✓]
```

---

## 📊 System Architecture Overview

**📁 Complete File Structure:**

```
src/main/java/com/project/toeicmvp/
├── ToeicMvpApplication.java ........................ Spring Boot entry point
├── config/
│   ├── SecurityConfig.java ........................ Spring Security configuration ⚠️
│   ├── WebConfig.java ............................. Web configuration (MIME types, resources)
│   ├── PasswordEncoderConfig.java ................. BCrypt password encoding
│   └── GlobalExceptionHandler.java ............... Exception handling (info leakage) ⚠️
├── controller/
│   ├── AuthController.java ........................ Login/Register endpoints
│   ├── ExamController.java ........................ Exam endpoints (GET/POST/PUT/DELETE)
│   ├── AdaptiveController.java ................... Adaptive exercise endpoints
│   ├── QuestionController.java ................... Question CRUD endpoints
│   ├── ProgressController.java ................... Progress/History endpoints
│   ├── AdminExamController.java .................. Admin exam management endpoints
│   └── AdminQuestionController.java ............. Admin question management endpoints
├── service/
│   ├── UserService.java .......................... User interface
│   ├── ExamService.java .......................... Exam service interface
│   ├── AdaptiveService.java ...................... Adaptive service interface
│   ├── QuestionService.java ...................... Question service interface
│   ├── ProgressService.java ...................... Progress service interface
│   └── impl/
│       ├── UserServiceImpl.java .................. User implementation
│       ├── ExamServiceImpl.java .................. Exam implementation ⚠️ RAND() performance
│       ├── AdaptiveServiceImpl.java ............. Adaptive implementation ⚠️ Security issues
│       ├── QuestionServiceImpl.java ............. Question implementation ⚠️ No permission check
│       └── ProgressServiceImpl.java ............. Progress implementation ⚠️ N+1 query
├── dto/
│   ├── QuestionDTO.java .......................... Response DTO (exposes answers) ⚠️
│   ├── QuestionImportDto.java ................... Import DTO
│   ├── ExamResultDTO.java ........................ Result DTO
│   ├── ProgressDTO.java .......................... Progress DTO
│   └── ApiResponse.java .......................... Generic API response wrapper
├── entity/
│   ├── User.java ................................ User entity (email, password, fullName, role)
│   ├── Question.java ............................. Question entity (content, options, skill_type)
│   ├── Exam.java ................................ Exam entity (score, status, date)
│   ├── ExamAnswer.java .......................... Answer entity (question, answer, is_correct)
│   ├── AdaptiveExercise.java .................... Adaptive exercise entity ⚠️ Missing question relationship
│   └── AdaptiveAnswer.java ...................... Adaptive answer entity
├── repository/
│   ├── UserRepository.java ....................... User queries
│   ├── ExamRepository.java ....................... Exam queries
│   ├── QuestionRepository.java ................... Question queries ⚠️ ORDER BY RAND()
│   ├── ExamAnswerRepository.java ................ Answer queries ⚠️ N+1 problem
│   ├── AdaptiveExerciseRepository.java ......... Adaptive queries
│   └── AdaptiveAnswerRepository.java ........... Adaptive answer queries
└── util/
    └── [Utility classes if any]

src/main/resources/
├── application.properties ........................ Database config ⚠️ empty password
├── data-init.sql ................................ Initial data script
├── static/
│   ├── css/
│   │   ├── style.css ............................. Main styling
│   │   ├── modern.css ............................ Modern theme
│   │   └── adaptive-split.css ................... Adaptive layout
│   ├── js/
│   │   └── dashboard.js .......................... Frontend logic
│   └── favicon-placeholder.txt
├── templates/
│   ├── layout.html ............................... Base template
│   ├── dashboard.html ............................ User dashboard
│   ├── auth/
│   │   ├── login.html ............................ Login form
│   │   └── register.html ......................... Register form
│   ├── exam/
│   │   ├── start.html ............................ Start exam page
│   │   ├── take_exam.html ........................ Exam interface
│   │   ├── result.html ........................... Result page
│   │   └── history.html .......................... Exam history
│   ├── adaptive/
│   │   └── exercise.html ......................... Adaptive exercise interface
│   ├── question/
│   │   └── management.html ....................... Question management
│   ├── user/
│   │   ├── dashboard.html ........................ User dashboard
│   │   └── progress.html ......................... Progress page
│   └── admin/
│       ├── dashboard.html ........................ Admin dashboard
│       ├── exams.html ............................ Admin exam list
│       └── questions.html ........................ Admin question list
```

🔴 **CRITICAL FILES TO FIX:**
1. `AdaptiveServiceImpl.java` - Missing question persistence (Lines 45-80, 90-157, 172-185)
2. `SecurityConfig.java` - Missing @EnableMethodSecurity, CSRF disabled (Lines 45-89, 47-51)
3. `QuestionServiceImpl.java` - No permission checks (Lines 166-174, 176-184)
4. `QuestionRepository.java` - ORDER BY RAND() performance issue
5. `GlobalExceptionHandler.java` - Exception detail leakage
6. `application.properties` - Empty password, debug logging
7. `QuestionDTO.java` - Exposes correctOption

┌─────────────────────────────────────────────────────────────────┐
│                     TOEIC MVP ARCHITECTURE                       │
└─────────────────────────────────────────────────────────────────┘

┌─────────────┐
│  FRONTEND   │ (Thymeleaf Templates + JavaScript)
│  (HTML/CSS) │
└──────┬──────┘
       │ HTTP requests (REST API)
       ▼
┌────────────────────────────────────────────────────────┐
│        SPRING BOOT APPLICATION LAYER                   │
├────────────────────────────────────────────────────────┤
│                                                        │
│  Controllers          Service Layer      Repositories  │
│  ───────────          ──────────────      ────────────  │
│                                                        │
│  ┌─────────────────┐  ┌──────────────┐  ┌────────────┐ │
│  │ AuthController  │  │ UserService  │  │UserRepo    │ │
│  └─────────────────┘  └──────────────┘  └────────────┘ │
│                                                        │
│  ┌─────────────────┐  ┌──────────────┐  ┌────────────┐ │
│  │ ExamController  │  │ ExamService  │  │ExamRepo    │ │
│  └─────────────────┘  └──────────────┘  └────────────┘ │
│                                                        │
│  ┌─────────────────┐  ┌──────────────┐  ┌────────────┐ │
│  │QuestionControl..│  │QuestionService  │QuestionRepo│ │
│  └─────────────────┘  └──────────────┘  └────────────┘ │
│                                                        │
│  ┌─────────────────┐  ┌──────────────┐  ┌────────────┐ │
│  │AdaptiveControl..│  │AdaptiveService  │AdaptiveRepo│ │
│  └─────────────────┘  └──────────────┘  └────────────┘ │
│                                                        │
│  ┌─────────────────┐  ┌──────────────┐  ┌────────────┐ │
│  │ProgressControl.│  │ProgressServ..│  │ProgressR..│ │
│  └─────────────────┘  └──────────────┘  └────────────┘ │
│                                                        │
│  Security Config (Spring Security)                    │
│  ├─ Authentication (Email + BCrypt Password)          │
│  ├─ Authorization (ADMIN, USER roles)                 │
│  └─ Session Management                               │
│                                                        │
└────────────────────────────────────────────────────────┘
       ▲
       │ JDBC/Hibernate
       ▼
┌────────────────────────────────────────────────────────┐
│           MYSQL DATABASE                               │
├────────────────────────────────────────────────────────┤
│                                                        │
│  ┌──────────┐  ┌──────────┐  ┌──────────┐            │
│  │  users   │  │ questions│  │  exams   │            │
│  ├──────────┤  ├──────────┤  ├──────────┤            │
│  │user_id   │  │question_ │  │exam_id   │            │
│  │email     │  │id        │  │user_id   │            │
│  │password  │  │content   │  │score     │            │
│  │fullName  │  │options   │  │status    │            │
│  │role      │  │skill_type│  │created_at│            │
│  └──────────┘  │explana.. │  └──────────┘            │
│                │created_by│                           │
│  ┌──────────┐  └──────────┘  ┌──────────┐            │
│  │   exam_  │                │exam_     │            │
│  │ answers  │  ┌──────────┐   │ answers  │            │
│  ├──────────┤  │adaptive_ │  ├──────────┤            │
│  │answer_id │  │exercises │  │answer_id │            │
│  │exam_id   │  ├──────────┤  │exam_id   │            │
│  │question_ │  │exercise_ │  │question_ │            │
│  │id        │  │id        │  │id        │            │
│  │answer    │  │user_id   │  │answer    │            │
│  │correct   │  │score     │  │is_correct│            │
│  └──────────┘  └──────────┘  └──────────┘            │
│                                                        │
│  ┌──────────────┐  ┌──────────┐                       │
│  │adaptive_     │  │progress_ │                       │
│  │answers       │  │tracking  │                       │
│  └──────────────┘  └──────────┘                       │
│                                                        │
└────────────────────────────────────────────────────────┘
```

---

## 🔐 Security Flow

```
REQUEST SECURITY FLOW:

1. User sends request
        ↓
2. Spring Security Filter Chain intercepts
        ↓
3. Check CORS configuration
        ├─ Is origin allowed? YES/NO
        ↓
4. Check CSRF token (for POST/PUT/DELETE)
        ├─ Is token valid? YES/NO
        ↓
5. Check authentication
        ├─ Is user logged in? YES/NO
        └─ If NO → Redirect to /login
        ↓
6. Check authorization
        ├─ Does user have required role? YES/NO
        ├─ For /api/admin/... → Must be ADMIN
        ├─ For /api/questions/... → Must be authenticated
        └─ If NO → Return 403 Forbidden
        ↓
7. Execute controller method
        ↓
8. Return response
```

---

## 📝 Summary

| Feature | Main Files | Status |
|---------|-----------|--------|
| **Authentication** | AuthController, SecurityConfig, UserService | ✅ Working |
| **Exam Taking** | ExamController, ExamServiceImpl, ExamRepository | ⚠️ RAND() slow |
| **Adaptive Learning** | AdaptiveController, AdaptiveServiceImpl | 🔴 Security issues |
| **Question Management** | QuestionController, QuestionServiceImpl | 🔴 No permission check |
| **Admin Dashboard** | AdminExamController, AdminQuestionController | ⚠️ Missing @EnableMethodSecurity |
| **Progress Tracking** | ProgressController, ProgressServiceImpl | ⚠️ N+1 query problem |
| **Exception Handling** | GlobalExceptionHandler | 🔴 Info leakage |
| **Security Config** | SecurityConfig | 🔴 CSRF disabled, missing method security |

**Legend:**
- ✅ Working
- ⚠️ Has performance/minor issues
- 🔴 Critical security issues

---

*Mỗi file được tham chiếu với path đầy đủ để dễ tìm và sửa!*
