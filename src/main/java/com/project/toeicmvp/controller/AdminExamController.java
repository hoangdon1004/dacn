package com.project.toeicmvp.controller;

import com.project.toeicmvp.entity.Exam;
import com.project.toeicmvp.repository.ExamRepository;
import com.project.toeicmvp.util.ApiResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/admin/exams")
@PreAuthorize("hasRole('ADMIN')")
public class AdminExamController {
    
    @Autowired
    private ExamRepository examRepository;
    
    /**
     * Get all exams with pagination
     */
    @GetMapping
    public ApiResponse<Page<Exam>> getAllExams(Pageable pageable) {
        Page<Exam> exams = examRepository.findAll(pageable);
        return ApiResponse.success("Lấy danh sách đề thi thành công", exams);
    }
    
    /**
     * Get exam details by ID
     */
    @GetMapping("/{id}")
    public ApiResponse<Exam> getExamDetail(@PathVariable Long id) {
        Exam exam = examRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Đề thi không tồn tại"));
        return ApiResponse.success("Lấy thông tin đề thi thành công", exam);
    }
    
    /**
     * Delete exam by ID
     */
    @DeleteMapping("/{id}")
    public ApiResponse<String> deleteExam(@PathVariable Long id) {
        if (!examRepository.existsById(id)) {
            throw new RuntimeException("Đề thi không tồn tại");
        }
        examRepository.deleteById(id);
        return ApiResponse.success("Xóa đề thi thành công", "Exam deleted");
    }
    
    /**
     * Search exams by user email or exam ID
     */
    @GetMapping("/search")
    public ApiResponse<Page<Exam>> searchExams(
            @RequestParam(required = false) String keyword,
            Pageable pageable) {
        Page<Exam> exams;
        if (keyword != null && !keyword.isEmpty()) {
            exams = examRepository.findByUserEmailContainingIgnoreCase(keyword, pageable);
        } else {
            exams = examRepository.findAll(pageable);
        }
        return ApiResponse.success("Tìm kiếm đề thi thành công", exams);
    }

    /**
     * Upload a new exam from a file
     */
    @PostMapping("/upload")
    public ApiResponse<String> uploadExam(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            return ApiResponse.error("Tệp rỗng, vui lòng chọn một tệp để tải lên");
        }
        // TODO: Add logic to parse the file and save questions to the database
        String message = "Tệp " + file.getOriginalFilename() + " đã được tải lên thành công!";
        return ApiResponse.success(message, null);
    }
}
