package com.project.toeicmvp.controller;

import com.project.toeicmvp.entity.User;
import com.project.toeicmvp.repository.AdaptiveExerciseRepository;
import com.project.toeicmvp.repository.ExamRepository;
import com.project.toeicmvp.repository.UserRepository;
import com.project.toeicmvp.util.ApiResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardApiController{

    @Autowired
    private ExamRepository examRepository;

    @Autowired
    private AdaptiveExerciseRepository adaptiveExerciseRepository;

    @Autowired
    private UserRepository userRepository;

    // Hàm helper lấy User hiện tại
    private User getAuthenticatedUser(Authentication auth) {
        if (auth == null || !auth.isAuthenticated()) return null;
        Object principal = auth.getPrincipal();
        String email = (principal instanceof UserDetails) ? ((UserDetails) principal).getUsername() : principal.toString();
        return userRepository.findByEmail(email).orElse(null);
    }

    // 1. API Thống kê tổng quan (Stats)
    @GetMapping("/stats")
    public ApiResponse<Map<String, Object>> getStats(Authentication auth) {
        User user = getAuthenticatedUser(auth);
        if (user == null) return ApiResponse.error("Unauthorized");

        Map<String, Object> data = new HashMap<>();

        // Lấy số liệu thật từ DB
        Integer totalExams = examRepository.findByUserOrderByCreatedAtDesc(user).size();
        Double avgScore = examRepository.getAverageScoreByUser(user);
        Integer totalAdaptive = adaptiveExerciseRepository.findByUserOrderByCreatedAtDesc(user).size();
        
        // Tính toán đơn giản cho mục tiêu (Ví dụ: Target 450 điểm)
        double currentAvg = (avgScore != null) ? avgScore : 0.0;
        int goalProgress = (int) Math.min(100, (currentAvg / 450.0) * 100);

        data.put("totalExams", totalExams);
        data.put("averageScore", Math.round(currentAvg));
        data.put("totalAdaptive", totalAdaptive);
        data.put("goalProgress", goalProgress); // % đạt mục tiêu

        return ApiResponse.success(data);
    }

    // 2. API Hoạt động gần đây (Recent Activity)
    @GetMapping("/recent-activity")
    public ApiResponse<List<Map<String, String>>> getRecentActivity(Authentication auth) {
        User user = getAuthenticatedUser(auth);
        if (user == null) return ApiResponse.error("Unauthorized");

        // Lấy 5 bài thi gần nhất
        return ApiResponse.success(
            examRepository.findByUserOrderByCreatedAtDesc(user).stream()
                .limit(5)
                .map(exam -> {
                    Map<String, String> activity = new HashMap<>();
                    activity.put("date", exam.getCreatedAt().toLocalDate().toString()); // Hoặc format đẹp hơn
                    activity.put("description", "📝 Đã làm bài thi thử - Điểm: " + exam.getTotalScore());
                    return activity;
                })
                .collect(Collectors.toList())
        );
    }
}