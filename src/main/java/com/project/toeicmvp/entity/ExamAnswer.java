package com.project.toeicmvp.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "exam_answers")
@Data
public class ExamAnswer {  // <--- Tên class này PHẢI khớp với tên file ExamAnswer.java
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long answerId;

    @ManyToOne
    @JoinColumn(name = "exam_id")
    private Exam exam;

    @ManyToOne
    @JoinColumn(name = "question_id")
    private Question question;

    private String selectedOption;
    private Boolean isCorrect;


    @Column(columnDefinition = "TEXT")
    private String explanation;
}