package com.project.toeicmvp.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller // Dùng @Controller để trả về HTML
@RequestMapping("/adaptive")
public class AdaptiveWebController {

    @GetMapping("/exercise") // Map đường dẫn: /adaptive/exercise
    public String adaptivePage(Model model) {
        // Đánh dấu trang hiện tại để Sidebar tô màu (nếu dùng layout chung)
        // model.addAttribute("currentPage", "adaptive"); 
        
        // Trả về file HTML nằm tại: src/main/resources/templates/adaptive/exercise.html
        return "adaptive/exercise"; 
    }
}