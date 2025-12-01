package com.project.toeicmvp.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class ViewController {

    // --- 1. USER ROUTES ---

    /* * ❌ ĐÃ XÓA ROUTE NÀY ĐỂ TRÁNH XUNG ĐỘT
     * Lý do: Đã có ProgressWebController xử lý đường dẫn "/progress" rồi.
     */
    // @GetMapping("/progress")
    // public String progress() {
    //     return "user/progress"; 
    // }

    // // Trang Luyện tập Adaptive
    // @GetMapping("/adaptive/exercise")
    // public String adaptiveExercise() {
    //     // Trả về file: src/main/resources/templates/adaptive/exercise.html
    //     return "adaptive/exercise";
    // }

    // --- 2. ADMIN ROUTES (Quản lý) ---
    
    @GetMapping("/admin/dashboard")
    public String adminDashboard() {
        return "admin/dashboard";
    }

    @GetMapping("/admin/users")
    public String adminUsers() {
        return "admin/users";
    }

    @GetMapping("/admin/exams")
    public String adminExams() {
        return "admin/exams"; 
    }

    @GetMapping("/admin/questions")
    public String adminQuestions() {
        return "admin/questions";
    }

    @GetMapping("/admin/reports")
    public String adminReports() {
        return "admin/reports";
    }
}