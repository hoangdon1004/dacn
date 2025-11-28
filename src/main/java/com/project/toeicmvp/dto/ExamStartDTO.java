package com.project.toeicmvp.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ExamStartDTO {
    private ExamDTO exam;
    private List<QuestionDTO> questions;
}
