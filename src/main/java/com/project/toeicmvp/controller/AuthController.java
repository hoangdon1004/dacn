package com.project.toeicmvp.controller;

import com.project.toeicmvp.service.UserService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class AuthController {

    @Autowired
    private UserService userService;

    @GetMapping("/login")
    public String showLoginForm(HttpSession session) {
        // Khởi tạo session trước khi Thymeleaf render để tránh lỗi commit response trước khi tạo CSRF token
        session.getId();
        return "auth/login";
    }

    @GetMapping("/register")
    public String showRegisterForm(HttpSession session) {
        session.getId();
        return "auth/register";
    }

    @PostMapping("/register")
    public String processRegister(@RequestParam String email, 
                                  @RequestParam String password,
                                  @RequestParam String fullName,
                                  Model model) {
        try {
            userService.registerUser(email, password, fullName);
            return "redirect:/login?success";
        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
            return "auth/register";
        }
    }
    
    // // Trang chủ (Root URL) - Điều hướng theo quyền
    // @GetMapping("/")
    // public String home(Authentication authentication) {
    //     if (authentication != null && authentication.isAuthenticated()) {
    //         // Check admin
    //         for (GrantedAuthority auth : authentication.getAuthorities()) {
    //             if (auth.getAuthority().equals("ROLE_ADMIN")) {
    //                 return "redirect:/admin/dashboard";
    //             }
    //         }
    //         // Mặc định về dashboard user
    //         return "redirect:/dashboard";
    //     }
    //     return "redirect:/login";
    // }
    
    // // --- CẬP NHẬT: Map cả 2 đường dẫn để tránh lỗi 404 ---
    // @GetMapping({"/dashboard", "/user/dashboard"})
    // public String userDashboard() {
    //     return "user/dashboard"; // File HTML nằm tại src/main/resources/templates/user/dashboard.html
    // }


    
}