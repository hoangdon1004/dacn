package com.project.toeicmvp.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ExamResultDTO {
    private Long examId;
    private Integer totalScore;
    private Integer vocabScore;
    private Integer grammarScore;
    private Integer readingScore;
    private Integer durationSeconds;
    private List<AnswerDetailDTO> answerDetails;
    private ScoreAnalysisDTO analysis;
}
