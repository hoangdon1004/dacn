package com.project.toeicmvp.dto;

import java.time.LocalDateTime;
import com.project.toeicmvp.util.QuestionStatus;
import com.project.toeicmvp.util.SkillType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class QuestionDTO {
    private Long questionId;
    private String content;
    private String optionA;
    private String optionB;
    private String optionC;
    private String optionD;
    private String correctOption;
    private SkillType skillType;
    private QuestionStatus status;
    private String explanation;

    // --- BỔ SUNG 2 TRƯỜNG THIẾU TẠI ĐÂY ---
    
    private LocalDateTime createdAt; // Lombok sẽ tự sinh hàm setCreatedAt()
    
    private String createdBy;        // Lombok sẽ tự sinh hàm setCreatedBy()
}