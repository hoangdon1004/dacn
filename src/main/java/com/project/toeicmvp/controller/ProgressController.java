package com.project.toeicmvp.controller;

import com.project.toeicmvp.service.ProgressService;
import com.project.toeicmvp.dto.ProgressDTO;
import com.project.toeicmvp.dto.ChartDataDTO;
import com.project.toeicmvp.entity.User;
import com.project.toeicmvp.util.ApiResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.time.YearMonth;
import java.util.List;

@RestController
@RequestMapping("/api/progress")
public class ProgressController {
    @Autowired
    private ProgressService progressService;
    
    @GetMapping
    public ApiResponse<ProgressDTO> getProgress(Authentication auth) {
        User user = (User) auth.getPrincipal();
        return ApiResponse.success(progressService.getProgress(user));
    }
    
    @GetMapping("/monthly")
    public ApiResponse<List<ChartDataDTO>> getMonthlyProgress(
            @RequestParam String month,
            Authentication auth) {
        User user = (User) auth.getPrincipal();
        YearMonth yearMonth = YearMonth.parse(month); // Format: YYYY-MM
        return ApiResponse.success(progressService.getMonthlyProgress(user, yearMonth));
    }
}
