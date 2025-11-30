package com.project.toeicmvp.controller;

import com.project.toeicmvp.dto.ExamResultDTO;
import com.project.toeicmvp.dto.QuestionDTO; // <--- Import DTO
import com.project.toeicmvp.entity.User;
import com.project.toeicmvp.repository.UserRepository;
import com.project.toeicmvp.service.ExamService;
import com.project.toeicmvp.service.QuestionService; // <--- Import Service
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
    private QuestionService questionService; // <--- Inject QuestionService

    @Autowired
    private UserRepository userRepository;

    // Hàm lấy User an toàn
    private User getAuthenticatedUser(Authentication auth) {
        if (auth == null || !auth.isAuthenticated()) return null;
        Object principal = auth.getPrincipal();
        String email = (principal instanceof UserDetails) ? ((UserDetails) principal).getUsername() : principal.toString();
        return userRepository.findByEmail(email).orElse(null);
    }

    // --- 1. TRANG LÀM BÀI (Đã sửa để đẩy dữ liệu câu hỏi qua) ---
    @GetMapping("/take")
    public String takeExamPage(Model model) {
        // Lấy 100 câu ngẫu nhiên (hoặc tất cả câu hỏi nếu chưa đủ 100)
        // Lưu ý: Đảm bảo bạn đã có câu hỏi trong DB thông qua bước Upload trước đó
        List<QuestionDTO> questions = questionService.getRandomQuestionsForExam(100);
        
        // Đẩy dữ liệu vào Model để Thymeleaf hiển thị
        model.addAttribute("questions", questions); 
        model.addAttribute("totalQuestions", questions.size());
        
        // Trả về file: src/main/resources/templates/exam/take_exam.html
        return "exam/take_exam"; 
    }

    // --- 2. TRANG KẾT QUẢ ---
    @GetMapping("/result/{id}")
    public String resultPage(@PathVariable Long id, Model model, Authentication auth) {
        User user = getAuthenticatedUser(auth);
        ExamResultDTO result = examService.getExamDetail(id, user);
        model.addAttribute("result", result);
        return "exam/result";
    }
}