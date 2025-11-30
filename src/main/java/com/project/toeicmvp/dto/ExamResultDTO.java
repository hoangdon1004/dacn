package com.project.toeicmvp.dto;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class ExamResultDTO {
    private Long examId;
    private Integer totalScore;
    private Integer readingScore;
    private Integer vocabScore;
    private Integer grammarScore;
    private Integer durationSeconds;
    private LocalDateTime examDate; // <--- Sửa lỗi setExamDate

    private int correctCount;       // <--- Sửa lỗi setCorrectCount
    private int wrongCount;         // <--- Sửa lỗi setWrongCount
    private int totalQuestions;     // <--- Sửa lỗi setTotalQuestions

    private List<AnswerDetailDTO> answerDetails;
    private ExamAnalysis analysis;  // <--- Sửa lỗi class ExamAnalysis

    @Data
    public static class ExamAnalysis {
        private List<SkillAnalysis> skillAnalysis;
    }

    @Data
    public static class SkillAnalysis {
        private String skillType;
        private int total;
        private int correct;
        private double accuracy;
    }
}