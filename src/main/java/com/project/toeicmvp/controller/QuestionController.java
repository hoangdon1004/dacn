package com.project.toeicmvp.controller;

import com.project.toeicmvp.dto.QuestionImportDto;
import com.project.toeicmvp.service.QuestionService;
import com.project.toeicmvp.dto.QuestionDTO;
import com.project.toeicmvp.dto.QuestionCreateDTO;
import com.project.toeicmvp.entity.User;
import com.project.toeicmvp.repository.UserRepository; // <--- QUAN TRỌNG
import com.project.toeicmvp.util.SkillType;
import com.project.toeicmvp.util.ApiResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails; // <--- QUAN TRỌNG
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/questions")
public class QuestionController {

    @Autowired
    private QuestionService questionService;

    @Autowired
    private UserRepository userRepository; // <--- Inject thêm Repository để tìm User

    // --- HÀM PHỤ: Lấy User Entity từ thông tin đăng nhập ---
    private User getAuthenticatedUser(Authentication auth) {
        // 1. Lấy UserDetails của Spring Security
        UserDetails userDetails = (UserDetails) auth.getPrincipal();
        
        // 2. Lấy email (username)
        String email = userDetails.getUsername();
        
        // 3. Tìm User Entity trong DB bằng email đó
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy người dùng: " + email));
    }

    // ... (Các API GET giữ nguyên) ...
    @GetMapping
    public ApiResponse<List<QuestionDTO>> getAllQuestions() {
        return ApiResponse.success(questionService.getAllQuestions());
    }
    
    @GetMapping("/skill/{skillType}")
    public ApiResponse<List<QuestionDTO>> getBySkill(@PathVariable SkillType skillType) {
        return ApiResponse.success(questionService.getQuestionsBySkill(skillType));
    }
    
    @GetMapping("/search")
    public ApiResponse<List<QuestionDTO>> search(@RequestParam String keyword) {
        return ApiResponse.success(questionService.searchQuestions(keyword));
    }
    
    @GetMapping("/random")
    public ApiResponse<List<QuestionDTO>> getRandomForExam(@RequestParam(defaultValue = "100") int count) {
        return ApiResponse.success(questionService.getRandomQuestionsForExam(count));
    }
    
    @GetMapping("/{id}")
    public ApiResponse<QuestionDTO> getById(@PathVariable Long id) {
        return ApiResponse.success(questionService.getQuestionById(id));
    }

    // --- CÁC API POST/PUT CẦN SỬA ---

    @PostMapping
    public ApiResponse<QuestionDTO> create(@RequestBody QuestionCreateDTO dto, Authentication auth) {
        User user = getAuthenticatedUser(auth); // <--- SỬA TẠI ĐÂY
        return ApiResponse.success("Câu hỏi được tạo thành công", questionService.createQuestion(dto, user));
    }

    @PostMapping("/batch-create")
    public ApiResponse<List<QuestionDTO>> batchCreate(@RequestBody List<QuestionImportDto> dtos, Authentication auth) {
        User user = getAuthenticatedUser(auth); // <--- SỬA TẠI ĐÂY
        List<QuestionDTO> result = questionService.createBatchQuestions(dtos, user);
        return ApiResponse.success("Đã lưu thành công " + result.size() + " câu hỏi.", result);
    }
    
    @PutMapping("/{id}")
    public ApiResponse<QuestionDTO> update(@PathVariable Long id, @RequestBody QuestionCreateDTO dto, Authentication auth) {
        User user = getAuthenticatedUser(auth); // <--- SỬA TẠI ĐÂY
        return ApiResponse.success("Câu hỏi được cập nhật thành công", questionService.updateQuestion(id, dto, user));
    }
    
    @DeleteMapping("/{id}")
    public ApiResponse<String> delete(@PathVariable Long id) {
        questionService.deleteQuestion(id);
        return ApiResponse.success("Câu hỏi được xóa thành công");
    }
}