package com.project.toeicmvp.controller;

import com.project.toeicmvp.entity.User;
import com.project.toeicmvp.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class QuestionWebController {

    @Autowired
    private UserRepository userRepository;

    private User getAuthenticatedUser(Authentication auth) {
        if (auth == null || !auth.isAuthenticated()) return null;
        Object principal = auth.getPrincipal();
        String email = (principal instanceof UserDetails) ? ((UserDetails) principal).getUsername() : principal.toString();
        return userRepository.findByEmail(email).orElse(null);
    }

    // --- 1. THÊM ĐOẠN NÀY ĐỂ REDIRECT ---
    @GetMapping("/questions")
    public String redirectToManage() {
        // Khi ai đó vào /questions -> Tự động chuyển hướng sang /questions/manage
        return "redirect:/questions/manage";
    }
    // ------------------------------------

    // Hàm cũ của bạn (Giữ nguyên)
    @GetMapping("/questions/manage") 
    public String manageQuestionsPage(Model model, Authentication auth) {
        User user = getAuthenticatedUser(auth);
        if (user != null && user.getRole() == User.UserRole.ADMIN) {
            return "redirect:/admin/questions";
        }
        model.addAttribute("user", user);
        return "user/questions";
    }
}