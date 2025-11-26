package com.project.toeicmvp.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "exams")
@Data
public class Exam {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long examId;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    private Integer totalScore;
    private Integer vocabScore;
    private Integer grammarScore;
    private Integer readingScore;
    private Integer durationSeconds;

    private LocalDateTime createdAt = LocalDateTime.now();
    
    // Quan hệ để truy vấn ngược: Lấy bài thi -> ra danh sách câu trả lời
    @OneToMany(mappedBy = "exam", cascade = CascadeType.ALL)
    private List<ExamAnswer> examAnswers;
}