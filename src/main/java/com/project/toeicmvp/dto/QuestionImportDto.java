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

    @Data
    public static class OptionDto {
        private String label; // A, B, C, D
        private String text;  // Nội dung đáp án
    }
}