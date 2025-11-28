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
    private String userAnswer;
    private String correctAnswer;
    private Boolean isCorrect;
    private String explanation;
    private SkillType skillType;
}
