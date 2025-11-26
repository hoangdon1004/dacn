package com.project.toeicmvp.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "adaptive_answers")
@Data
public class AdaptiveAnswer {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long answerId;

    @ManyToOne
    @JoinColumn(name = "exercise_id")
    private AdaptiveExercise adaptiveExercise;

    @ManyToOne
    @JoinColumn(name = "question_id")
    private Question question;

    private String selectedOption; // Đáp án user chọn
    private Boolean isCorrect;     // Đúng hay sai
    
    @Column(columnDefinition = "TEXT")
    private String explanation;    // Lưu lại giải thích tại thời điểm làm bài (nếu cần)
}