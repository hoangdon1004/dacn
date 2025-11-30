package com.project.toeicmvp.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AdaptiveExerciseDTO {
    private Long exerciseId;
    private Integer totalScore;
    private LocalDateTime createdAt;
    private Integer questionCount;
    private Double accuracy;
    private List<QuestionDTO> questions;
}
