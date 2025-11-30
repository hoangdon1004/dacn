package com.project.toeicmvp.dto;

import com.project.toeicmvp.util.SkillType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AnswerDetailDTO {
    private Long questionId;
    private String questionContent;
    
    // --- HAI TRƯỜNG QUAN TRỌNG NHẤT ---
    private String selectedOption; 
    private String correctOption;
    // ----------------------------------

    private Boolean isCorrect; // Dùng Boolean Wrapper
    private String explanation;
    private SkillType skillType;
}