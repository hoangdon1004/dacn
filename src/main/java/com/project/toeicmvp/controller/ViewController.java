package com.project.toeicmvp.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.security.access.prepost.PreAuthorize;

@Controller
public class ViewController {
    
    @GetMapping("/exam/start")
    public String startExam() {
        return "exam/start";
    }
    
    @GetMapping("/exam/take")
    public String takeExam() {
        return "exam/exam";
    }
    
    @GetMapping("/exam/result")
    public String examResult() {
        return "exam/result";
    }
    
    @GetMapping("/exam/history")
    public String examHistory() {
        return "exam/history";
    }
    
    @GetMapping("/progress")
    public String progress() {
        return "progress/progress";
    }
    
    @GetMapping("/questions")
    public String questionManagement() {
        return "question/management";
    }
    
    @GetMapping("/adaptive/exercise")
    public String adaptiveExercise() {
        return "adaptive/exercise";
    }

    // Admin Routes - Require ADMIN role
    @GetMapping("/admin/dashboard")
    @PreAuthorize("hasRole('ADMIN')")
    public String adminDashboard() {
        return "admin/dashboard";
    }

    @GetMapping("/admin/users")
    @PreAuthorize("hasRole('ADMIN')")
    public String adminUsers() {
        return "admin/users";
    }

    @GetMapping("/admin/exams")
    @PreAuthorize("hasRole('ADMIN')")
    public String adminExams() {
        return "admin/exams";
    }

    @GetMapping("/admin/questions")
    @PreAuthorize("hasRole('ADMIN')")
    public String adminQuestions() {
        return "admin/questions";
    }

    @GetMapping("/admin/reports")
    @PreAuthorize("hasRole('ADMIN')")
    public String adminReports() {
        return "admin/reports";
    }
}
