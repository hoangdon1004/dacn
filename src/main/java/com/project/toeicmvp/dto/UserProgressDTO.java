package com.project.toeicmvp.dto;

import lombok.Data;
import java.util.List;

@Data
public class UserProgressDTO {
    private int totalExams;
    private double averageScore;
    
    // --- SỬA TÊN BIẾN TẠI ĐÂY ĐỂ KHỚP VỚI CONTROLLER ---
    private double vocabularyScore; // Lombok sẽ sinh ra setVocabularyScore()
    private double grammarScore;    // Lombok sẽ sinh ra setGrammarScore()
    // ----------------------------------------------------
    
    // Biến cũ (nếu có) hãy xóa đi hoặc đổi tên như trên
    // private double averageVocabScore; <--- Xóa dòng này nếu có
    // private double averageGrammarScore; <--- Xóa dòng này nếu có

    private List<ExamDTO> recentExams;
}