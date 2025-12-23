package com.project.toeicmvp.dto;

import lombok.Data;
import java.util.List;

@Data
public class QuestionImportDto {
    private Integer number;
    private String text; // Nội dung câu hỏi
    private String type; // MULTIPLE_CHOICE, FILL_IN_BLANK
    private List<OptionDto> options;
    private String passage; // Đoạn văn (nếu có)
    private String correctAnswer; // Đáp án đúng: A, B, C, hoặc D
    private String explanation; // Giải thích vì sao đáp án này đúng
    private String skillType; // VOCABULARY, GRAMMAR, READING, LISTENING

    @Data
    public static class OptionDto {
        private String label; // A, B, C, D
        private String text;  // Nội dung đáp án
    }
}