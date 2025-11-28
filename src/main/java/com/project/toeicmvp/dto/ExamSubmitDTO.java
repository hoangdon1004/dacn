package com.project.toeicmvp.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import jakarta.validation.constraints.NotNull;
import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ExamSubmitDTO {
    @NotNull
    private Long examId;
    
    @NotNull
    private Integer durationSeconds;
    
    @NotNull
    private Map<Long, String> answers; // questionId -> selectedOption (A, B, C, D)
}
