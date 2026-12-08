package com.project.toeicmvp.controller;

import com.project.toeicmvp.dto.QuestionImportDto;
import com.project.toeicmvp.service.QuestionService;
import com.project.toeicmvp.dto.QuestionDTO;
import com.project.toeicmvp.dto.QuestionCreateDTO;
import com.project.toeicmvp.entity.User;
import com.project.toeicmvp.repository.UserRepository;
import com.project.toeicmvp.util.QuestionStatus;
import com.project.toeicmvp.util.SkillType;
import com.project.toeicmvp.util.ApiResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/questions")
public class QuestionController {

    @Autowired
    private QuestionService questionService;

    @Autowired
    private UserRepository userRepository;

    // --- HÀM PHỤ: Lấy User Entity từ thông tin đăng nhập ---
    private User getAuthenticatedUser(Authentication auth) {
        if (auth == null || !auth.isAuthenticated()) {
             throw new RuntimeException("Bạn cần đăng nhập để thực hiện chức năng này");
        }
        
        Object principal = auth.getPrincipal();
        String email;
        if (principal instanceof UserDetails) {
             email = ((UserDetails) principal).getUsername();
        } else {
             email = principal.toString();
        }
        
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy người dùng: " + email));
    }

    // 1. Lấy danh sách câu hỏi (Phân quyền Admin/User)
    @GetMapping
    public ApiResponse<List<QuestionDTO>> getAllQuestions(Authentication auth) {
        User currentUser = getAuthenticatedUser(auth);

        // Kiểm tra quyền và trả về dữ liệu tương ứng
        if (currentUser.getRole() == User.UserRole.ADMIN) {
            // Admin thấy hết
            return ApiResponse.success(questionService.getAllQuestions());
        } else {
            // User thường chỉ thấy câu của mình (Cần đảm bảo Service đã có hàm này)
            return ApiResponse.success(questionService.getQuestionsByUser(currentUser));
        }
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

    // --- CÁC API POST/PUT ---

    @PostMapping
    public ApiResponse<QuestionDTO> create(@RequestBody QuestionCreateDTO dto, Authentication auth) {
        User user = getAuthenticatedUser(auth);
        return ApiResponse.success("Câu hỏi được tạo thành công", questionService.createQuestion(dto, user));
    }

    // --- API UPLOAD FILE (ĐÃ CẬP NHẬT PHÂN LOẠI PRIVATE / PENDING / APPROVED) ---
    @PostMapping("/batch-create")
    public ApiResponse<Object> batchCreate(
            @RequestBody List<QuestionImportDto> dtos,
            @RequestParam(defaultValue = "PRIVATE") String visibility,
            Authentication auth) {
        User user = getAuthenticatedUser(auth);

        QuestionStatus targetStatus;
        if (user.getRole() == User.UserRole.ADMIN) {
            targetStatus = QuestionStatus.APPROVED;
        } else if ("PUBLIC".equalsIgnoreCase(visibility) || "PENDING".equalsIgnoreCase(visibility)) {
            targetStatus = QuestionStatus.PENDING;
        } else {
            targetStatus = QuestionStatus.PRIVATE;
        }

        int totalRequest = dtos.size();
        List<QuestionDTO> savedList = questionService.createBatchQuestions(dtos, user, targetStatus);

        int savedCount = savedList.size();
        int duplicateCount = totalRequest - savedCount;
        String message = String.format("Hoàn tất! Đã thêm %d câu mới. Bỏ qua %d câu trùng lặp.", savedCount, duplicateCount);

        return ApiResponse.success(message, savedList);
    }

    @PutMapping("/{id}/status")
    public ApiResponse<QuestionDTO> updateStatus(
            @PathVariable Long id,
            @RequestParam QuestionStatus status,
            Authentication auth) {
        User currentUser = getAuthenticatedUser(auth);
        if (currentUser == null || currentUser.getRole() != User.UserRole.ADMIN) {
            return ApiResponse.error("Chỉ Admin mới có quyền duyệt câu hỏi");
        }
        return ApiResponse.success("Đã cập nhật trạng thái câu hỏi", questionService.updateQuestionStatus(id, status));
    }
    
    @PutMapping("/{id}")
    public ApiResponse<QuestionDTO> update(@PathVariable Long id, @RequestBody QuestionCreateDTO dto, Authentication auth) {
        User user = getAuthenticatedUser(auth);
        // (Tùy chọn) Kiểm tra quyền: Chỉ cho sửa câu của mình nếu không phải Admin
        return ApiResponse.success("Câu hỏi được cập nhật thành công", questionService.updateQuestion(id, dto, user));
    }
    
    @DeleteMapping("/{id}")
    public ApiResponse<String> delete(@PathVariable Long id, Authentication auth) {
        User currentUser = getAuthenticatedUser(auth);
        QuestionDTO q = questionService.getQuestionById(id);
        boolean isAdmin = currentUser != null && currentUser.getRole() == User.UserRole.ADMIN;
        boolean isOwner = currentUser != null && currentUser.getEmail().equals(q.getCreatedBy());
        if (!isAdmin && !isOwner) {
            return ApiResponse.error("Bạn không có quyền xóa câu hỏi này");
        }
        questionService.deleteQuestion(id);
        return ApiResponse.success("Câu hỏi được xóa thành công");
    }
}