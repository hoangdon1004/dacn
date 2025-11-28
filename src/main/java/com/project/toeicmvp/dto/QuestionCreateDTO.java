package com.project.toeicmvp.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import com.project.toeicmvp.util.SkillType;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class QuestionCreateDTO {
    @NotBlank(message = "Content cannot be blank")
    private String content;
    
    @NotBlank
    private String optionA;
    
    @NotBlank
    private String optionB;
    
    @NotBlank
    private String optionC;
    
    @NotBlank
    private String optionD;
    
    @NotNull
    private String correctOption; // A, B, C, D
    
    @NotNull
    private SkillType skillType;
    
    private String explanation;
}
