package com.project.toeicmvp.controller;

import com.project.toeicmvp.service.AdaptiveService;
import com.project.toeicmvp.service.ExamService;
import com.project.toeicmvp.dto.AdaptiveExerciseDTO;
import com.project.toeicmvp.entity.Question;
import com.project.toeicmvp.entity.User;
import com.project.toeicmvp.util.ApiResponse;
import com.project.toeicmvp.util.SkillType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/adaptive")
public class AdaptiveController {
    @Autowired
    private AdaptiveService adaptiveService;
    
    @Autowired
    private ExamService examService;
    
    @PostMapping("/generate")
    public ApiResponse<List<Question>> generateExercise(
            @RequestBody Map<SkillType, Double> skillAccuracies,
            Authentication auth) {
        User user = (User) auth.getPrincipal();
        List<Question> questions = adaptiveService.generateAdaptiveExercise(user, skillAccuracies);
        return ApiResponse.success("Bài luyện tập được sinh thành công", questions);
    }
    
    @PostMapping("/submit")
    public ApiResponse<AdaptiveExerciseDTO> submitExercise(
            @RequestParam Long exerciseId,
            @RequestBody Map<Long, String> answers,
            Authentication auth) {
        User user = (User) auth.getPrincipal();
        AdaptiveExerciseDTO result = adaptiveService.submitAdaptiveExercise(exerciseId, answers, user);
        return ApiResponse.success("Bài luyện tập nộp thành công", result);
    }
    
    @GetMapping("/history")
    public ApiResponse<List<AdaptiveExerciseDTO>> getHistory(Authentication auth) {
        User user = (User) auth.getPrincipal();
        return ApiResponse.success(adaptiveService.getAdaptiveHistory(user));
    }
}
