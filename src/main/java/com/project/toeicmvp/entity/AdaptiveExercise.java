package com.project.toeicmvp.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "adaptive_exercises")
@Data
public class AdaptiveExercise {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long exerciseId;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    private Integer totalScore; // Điểm số của bài luyện tập này

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    // Quan hệ 1-N: Một bài luyện tập có nhiều câu trả lời
    @OneToMany(mappedBy = "adaptiveExercise", cascade = CascadeType.ALL)
    private List<AdaptiveAnswer> adaptiveAnswers;
}