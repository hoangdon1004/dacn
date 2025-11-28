package com.project.toeicmvp.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProgressDTO {
    private Integer totalExams;
    private Double averageScore;
    private Double averageVocabScore;
    private Double averageGrammarScore;
    private Double averageReadingScore;
    private LocalDateTime lastExamDate;
    private List<ExamDTO> recentExams;
    private List<ChartDataDTO> scoreHistory;
}
