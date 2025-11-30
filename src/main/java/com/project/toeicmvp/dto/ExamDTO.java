package com.project.toeicmvp.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ExamDTO {
    private Long examId;
    private Long userId;          // <--- Sửa lỗi setUserId
    private Integer totalScore;
    private Integer vocabScore;
    private Integer grammarScore;
    private Integer readingScore;
    private Integer durationSeconds;
    private LocalDateTime examDate; // <--- Sửa lỗi setExamDate
}