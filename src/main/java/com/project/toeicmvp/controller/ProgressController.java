package com.project.toeicmvp.controller;

import com.project.toeicmvp.dto.UserProgressDTO;
import com.project.toeicmvp.entity.User;
import com.project.toeicmvp.repository.UserRepository;
import com.project.toeicmvp.service.ProgressService;
import com.project.toeicmvp.util.ApiResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController // <--- Đổi thành RestController để trả về JSON
@RequestMapping("/api/progress") // <--- Đường dẫn API
public class ProgressController {

    @Autowired
    private ProgressService progressService;

    @Autowired
    private UserRepository userRepository;

    private User getAuthenticatedUser(Authentication auth) {
        if (auth == null || !auth.isAuthenticated()) {
            return null;
        }
        Object principal = auth.getPrincipal();
        String email;
        if (principal instanceof UserDetails) {
            email = ((UserDetails) principal).getUsername();
        } else {
            email = principal.toString();
        }
        return userRepository.findByEmail(email).orElse(null);
    }

    @GetMapping
    public ApiResponse<UserProgressDTO> getUserProgress(Authentication auth) {
        User user = getAuthenticatedUser(auth);
        
        if (user == null) {
            return ApiResponse.error("Vui lòng đăng nhập để xem tiến độ.");
        }

        UserProgressDTO progress = progressService.getUserProgress(user);

        // Kiểm tra null để tránh lỗi
        if (progress == null) {
            progress = new UserProgressDTO();
            progress.setTotalExams(0);
            progress.setAverageScore(0.0);
            // Sửa tên hàm setter cho khớp với DTO UserProgressDTO
            progress.setVocabularyScore(0.0); 
            progress.setGrammarScore(0.0);
        }

        return ApiResponse.success(progress);
    }
}