package com.project.toeicmvp.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller // Quan trọng: Dùng @Controller để trả về HTML
public class ProgressWebController {

    @GetMapping("/progress") // Đường dẫn trên trình duyệt
    public String showProgressPage() {
        // Trả về file: src/main/resources/templates/user/progress.html
        // Lưu ý: Nếu file của bạn nằm trong folder 'progress', hãy đổi thành "progress/progress"
        return "user/progress"; 
    }
}