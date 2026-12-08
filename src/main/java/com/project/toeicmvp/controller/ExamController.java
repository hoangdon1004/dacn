package com.project.toeicmvp.controller;

import com.project.toeicmvp.dto.ExamDTO;
import com.project.toeicmvp.dto.ExamResultDTO;
import com.project.toeicmvp.dto.ExamStartDTO;
import com.project.toeicmvp.dto.ExamSubmitDTO;
import com.project.toeicmvp.dto.QuestionDTO;
import com.project.toeicmvp.entity.User;
import com.project.toeicmvp.repository.UserRepository; // <--- Cần thêm Repository để tìm User
import com.project.toeicmvp.service.ExamService;
import com.project.toeicmvp.service.QuestionService;
import com.project.toeicmvp.util.ApiResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/exams")
public class ExamController {

    @Autowired
    private ExamService examService;

    @Autowired
    private QuestionService questionService;

    @Autowired
    private UserRepository userRepository; // <--- Inject thêm cái này để sửa lỗi ClassCastException

    // --- HÀM PHỤ: Lấy User Entity an toàn từ Authentication ---
    private User getAuthenticatedUser(Authentication auth) {
        if (auth == null || !auth.isAuthenticated()) {
            throw new RuntimeException("Bạn cần đăng nhập để thực hiện chức năng này.");
        }
        
        Object principal = auth.getPrincipal();
        String email;
        
        if (principal instanceof UserDetails) {
            email = ((UserDetails) principal).getUsername();
        } else {
            email = principal.toString();
        }

        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy thông tin người dùng: " + email));
    }
    // -----------------------------------------------------------

    @PostMapping("/start")
    public ApiResponse<ExamStartDTO> startExam(Authentication auth) {
        try {
            // 1. Lấy User hiện tại (An toàn, không bị lỗi ép kiểu)
            User user = getAuthenticatedUser(auth);

            // 2. Tạo một lượt thi mới trong Database (Trạng thái: Đang làm)
            ExamDTO exam = examService.startNewExam(user);

            // 3. Lấy bộ câu hỏi (gồm câu chung APPROVED + câu PRIVATE của User)
            List<QuestionDTO> questions = questionService.getRandomQuestionsForExam(100, user);

            // 4. Đóng gói trả về Client
            ExamStartDTO response = new ExamStartDTO(exam, questions);
            return ApiResponse.success("Bắt đầu bài thi thành công", response);

        } catch (Exception e) {
            e.printStackTrace(); // Log lỗi ra console server để debug
            return ApiResponse.error("Lỗi khi bắt đầu bài thi: " + e.getMessage());
        }
    }

    @PostMapping("/submit")
    public ApiResponse<ExamResultDTO> submit(@RequestBody ExamSubmitDTO dto, Authentication auth) {
        try {
            User user = getAuthenticatedUser(auth);
            
            // Gọi service tính điểm và lưu kết quả
            ExamResultDTO result = examService.submitExam(
                dto.getExamId(), 
                dto.getAnswers(), 
                dto.getDurationSeconds(), 
                user
            );
            
            return ApiResponse.success("Nộp bài thành công", result);
        } catch (Exception e) {
            return ApiResponse.error("Lỗi khi nộp bài: " + e.getMessage());
        }
    }

    @GetMapping("/history")
    public ApiResponse<List<ExamDTO>> getHistory(Authentication auth) {
        User user = getAuthenticatedUser(auth);
        return ApiResponse.success(examService.getExamHistory(user));
    }

    @GetMapping("/{id}")
    public ApiResponse<ExamResultDTO> getDetail(@PathVariable Long id, Authentication auth) {
        User user = getAuthenticatedUser(auth);
        // Cần đảm bảo user chỉ xem được bài thi của chính mình (Logic này nên nằm trong Service)
        return ApiResponse.success(examService.getExamDetail(id, user));
    }
}