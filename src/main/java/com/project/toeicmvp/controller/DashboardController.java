package com.project.toeicmvp.controller;

import com.project.toeicmvp.entity.User;
import com.project.toeicmvp.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller // QUAN TRỌNG: Dùng @Controller để trả về giao diện HTML
public class DashboardController {

    @Autowired
    private UserRepository userRepository;

    // --- HÀM PHỤ: Lấy thông tin User an toàn từ Session ---
    private User getAuthenticatedUser(Authentication auth) {
        if (auth == null || !auth.isAuthenticated()) {
            return null;
        }
        
        Object principal = auth.getPrincipal();
        String email;
        
        // Kiểm tra xem principal là UserDetails hay String (để tránh lỗi ClassCastException)
        if (principal instanceof UserDetails) {
            email = ((UserDetails) principal).getUsername();
        } else {
            email = principal.toString();
        }
        
        // Tìm user trong DB để lấy đầy đủ thông tin (FullName, Role...)
        return userRepository.findByEmail(email).orElse(null);
    }

    // --- HÀM CHÍNH: Hiển thị Dashboard ---
    // Map cả 3 đường dẫn vào cùng 1 giao diện
    @GetMapping({"/", "/dashboard", "/user/dashboard"})
    public String dashboard(Model model, Authentication auth) {
        if (auth != null && auth.getAuthorities().stream()
                .anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()))) {
            return "redirect:/admin/dashboard";
        }

        // 1. Lấy thông tin người dùng hiện tại
        User user = getAuthenticatedUser(auth);
        
        // 2. Gửi thông tin sang HTML (để hiển thị "Xin chào, Nguyễn Văn A")
        if (user != null) {
            model.addAttribute("user", user);
        }

        // 3. Đánh dấu trang hiện tại là 'dashboard' 
        // (Để file layout.html biết mà tô màu menu Dashboard)
        model.addAttribute("currentPage", "dashboard");

        // 4. Trả về file HTML nằm tại: src/main/resources/templates/user/dashboard.html
        return "user/dashboard"; 
    }
}