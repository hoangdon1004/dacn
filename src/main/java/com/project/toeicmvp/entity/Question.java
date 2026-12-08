package com.project.toeicmvp.entity;

import com.project.toeicmvp.util.QuestionStatus;
import com.project.toeicmvp.util.SkillType;
import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Entity
@Table(name = "questions")
@Data
public class Question {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long questionId;

    // Nội dung câu hỏi (Đã OK vì có TEXT)
    @Column(columnDefinition = "TEXT", nullable = false)
    private String content;

    // --- SỬA LẠI 4 DÒNG NÀY ---
    // Đổi sang TEXT để chứa được đáp án dài của Part 6
    @Column(columnDefinition = "TEXT")
    private String optionA;

    @Column(columnDefinition = "TEXT")
    private String optionB;

    @Column(columnDefinition = "TEXT")
    private String optionC;

    @Column(columnDefinition = "TEXT")
    private String optionD;
    // ---------------------------

    private String correctOption; // A, B, C, D (Giữ nguyên)

    @Enumerated(EnumType.STRING)
    private SkillType skillType;

    @Enumerated(EnumType.STRING)
    private QuestionStatus status = QuestionStatus.APPROVED;

    @Column(columnDefinition = "TEXT")
    private String explanation;

    private boolean isDeleted = false;

    @ManyToOne
    @JoinColumn(name = "created_by")
    private User createdBy;

    private LocalDateTime createdAt = LocalDateTime.now();
}