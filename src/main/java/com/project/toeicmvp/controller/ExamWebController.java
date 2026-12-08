package com.project.toeicmvp.controller;

import com.project.toeicmvp.dto.ExamDTO;
import com.project.toeicmvp.dto.ExamResultDTO;
import com.project.toeicmvp.dto.QuestionDTO;
import com.project.toeicmvp.entity.User;
import com.project.toeicmvp.repository.UserRepository;
import com.project.toeicmvp.service.ExamService;
import com.project.toeicmvp.service.QuestionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

@Controller
@RequestMapping("/exam")
public class ExamWebController {

    @Autowired
    private ExamService examService;

    @Autowired
    private QuestionService questionService;

    @Autowired
    private UserRepository userRepository;

    // Hàm lấy User an toàn từ Session
    private User getAuthenticatedUser(Authentication auth) {
        if (auth == null || !auth.isAuthenticated()) return null;
        Object principal = auth.getPrincipal();
        String email = (principal instanceof UserDetails) ? ((UserDetails) principal).getUsername() : principal.toString();
        return userRepository.findByEmail(email).orElse(null);
    }

    // --- 1. TRANG BẮT ĐẦU (Thêm hàm này để sửa lỗi 404 /exam/start) ---
    @GetMapping("/start")
    public String startExam() {
        // Khi người dùng bấm nút "Take Another Exam" hoặc truy cập /exam/start
        // Chuyển hướng ngay lập tức sang trang làm bài
        return "redirect:/exam/take";
    }

    // --- 2. TRANG LÀM BÀI (Đổ dữ liệu câu hỏi vào Model) ---
    @GetMapping("/take")
    public String takeExamPage(Model model, Authentication auth) {
        User user = getAuthenticatedUser(auth);
        List<QuestionDTO> questions = questionService.getRandomQuestionsForExam(100, user);
        
        // Đẩy danh sách câu hỏi vào Model để Thymeleaf hiển thị
        model.addAttribute("questions", questions); 
        model.addAttribute("totalQuestions", questions.size());
        
        // Trả về file: src/main/resources/templates/exam/take_exam.html
        return "exam/take_exam"; 
    }

    // --- 3. TRANG KẾT QUẢ CHI TIẾT ---
    @GetMapping("/result/{id}")
    public String resultPage(@PathVariable Long id, Model model, Authentication auth) {
        User user = getAuthenticatedUser(auth);
        // Lấy chi tiết kết quả bài thi
        ExamResultDTO result = examService.getExamDetail(id, user);
        model.addAttribute("result", result);
        
        return "exam/result"; // File: templates/exam/result.html
    }

    // --- 4. TRANG LỊCH SỬ THI ---
    @GetMapping("/history")
    public String historyPage(Model model, Authentication auth) {
        User user = getAuthenticatedUser(auth);
        // Lấy danh sách lịch sử thi
        List<ExamDTO> history = examService.getExamHistory(user);
        
        model.addAttribute("history", history);
        
        return "exam/history"; // File: templates/exam/history.html
    }
}