package com.project.toeicmvp.repository;

import com.project.toeicmvp.entity.ExamAnswer;
import com.project.toeicmvp.entity.Exam;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface ExamAnswerRepository extends JpaRepository<ExamAnswer, Long> {
    List<ExamAnswer> findByExam(Exam exam);
    
    @Query("SELECT COUNT(ea) FROM ExamAnswer ea WHERE ea.exam = :exam AND ea.isCorrect = true")
    Integer countCorrectAnswers(@Param("exam") Exam exam);
    
    @Query("SELECT ea FROM ExamAnswer ea WHERE ea.exam = :exam AND ea.isCorrect = false")
    List<ExamAnswer> findIncorrectAnswers(@Param("exam") Exam exam);
}
