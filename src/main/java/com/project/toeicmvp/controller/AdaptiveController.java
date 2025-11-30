package com.project.toeicmvp.controller;

import com.project.toeicmvp.dto.AdaptiveExerciseDTO;
import com.project.toeicmvp.entity.User;
import com.project.toeicmvp.repository.UserRepository; // <--- Cần thêm Repository
import com.project.toeicmvp.service.AdaptiveService;
import com.project.toeicmvp.util.ApiResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/adaptive")
public class AdaptiveController {

    @Autowired
    private AdaptiveService adaptiveService;

    @Autowired
    private UserRepository userRepository; // <--- Inject để lấy user an toàn

    // --- HÀM PHỤ: Lấy User Entity an toàn (Tránh lỗi ClassCastException) ---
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
    // -----------------------------------------------------------------------

    // 1. BẮT ĐẦU BÀI LUYỆN TẬP (AUTO GENERATE)
    // Frontend gọi: POST /api/adaptive/start
    @PostMapping("/start")
    public ApiResponse<AdaptiveExerciseDTO> startAdaptiveExercise(Authentication auth) {
        User user = getAuthenticatedUser(auth);
        
        // Gọi Service tự động phân tích điểm yếu và tạo bài tập
        AdaptiveExerciseDTO exercise = adaptiveService.createAdaptiveExercise(user);
        
        return ApiResponse.success("Tạo bài luyện tập thành công", exercise);
    }

    // 2. NỘP BÀI LUYỆN TẬP
    // Frontend gọi: POST /api/adaptive/submit?exerciseId=...
    @PostMapping("/submit")
    public ApiResponse<AdaptiveExerciseDTO> submitExercise(
            @RequestParam Long exerciseId,
            @RequestBody Map<Long, String> answers,
            Authentication auth) {
        
        User user = getAuthenticatedUser(auth);
        
        AdaptiveExerciseDTO result = adaptiveService.submitAdaptiveExercise(exerciseId, answers, user);
        
        return ApiResponse.success("Đã chấm điểm bài luyện tập", result);
    }

    // 3. XEM LỊCH SỬ LUYỆN TẬP
    @GetMapping("/history")
    public ApiResponse<List<AdaptiveExerciseDTO>> getHistory(Authentication auth) {
        User user = getAuthenticatedUser(auth);
        return ApiResponse.success(adaptiveService.getAdaptiveHistory(user));
    }
}