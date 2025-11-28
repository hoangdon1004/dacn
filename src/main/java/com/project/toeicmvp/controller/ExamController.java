package com.project.toeicmvp.controller;

import com.project.toeicmvp.service.ExamService;
import com.project.toeicmvp.service.QuestionService;
import com.project.toeicmvp.dto.ExamDTO;
import com.project.toeicmvp.dto.ExamResultDTO;
import com.project.toeicmvp.dto.ExamStartDTO;
import com.project.toeicmvp.dto.QuestionDTO;
import com.project.toeicmvp.dto.ExamSubmitDTO;
import com.project.toeicmvp.entity.User;
import com.project.toeicmvp.util.ApiResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/exams")
public class ExamController {
    @Autowired
    private ExamService examService;
    
    @Autowired
    private QuestionService questionService;
    
    @PostMapping("/start")
    public ApiResponse<ExamStartDTO> startExam(Authentication auth) {
        // This endpoint is public - can be called without authentication
        // But if user is authenticated, we track their exam
        User user = null;
        
        try {
            if (auth != null && auth.isAuthenticated() && auth.getPrincipal() instanceof User) {
                user = (User) auth.getPrincipal();
                ExamDTO exam = examService.startNewExam(user);
                List<QuestionDTO> questions = questionService.getRandomQuestionsForExam(100);
                ExamStartDTO response = new ExamStartDTO(exam, questions);
                return ApiResponse.success("Bài thi bắt đầu thành công", response);
            } else {
                // For unauthenticated users, return questions only
                List<QuestionDTO> questions = questionService.getRandomQuestionsForExam(100);
                ExamStartDTO response = new ExamStartDTO(null, questions);
                return ApiResponse.success("Bài thi bắt đầu thành công", response);
            }
        } catch (Exception e) {
            return ApiResponse.error("Lỗi khi bắt đầu bài thi: " + e.getMessage());
        }
    }
    
    @PostMapping("/submit")
    public ApiResponse<ExamResultDTO> submit(@RequestBody ExamSubmitDTO dto, Authentication auth) {
        User user = (User) auth.getPrincipal();
        ExamResultDTO result = examService.submitExam(dto.getExamId(), dto.getAnswers(), dto.getDurationSeconds(), user);
        return ApiResponse.success("Bài thi nộp thành công", result);
    }
    
    @GetMapping("/history")
    public ApiResponse<List<ExamDTO>> getHistory(Authentication auth) {
        User user = (User) auth.getPrincipal();
        return ApiResponse.success(examService.getExamHistory(user));
    }
    
    @GetMapping("/{id}")
    public ApiResponse<ExamResultDTO> getDetail(@PathVariable Long id, Authentication auth) {
        User user = (User) auth.getPrincipal();
        return ApiResponse.success(examService.getExamDetail(id, user));
    }
}
