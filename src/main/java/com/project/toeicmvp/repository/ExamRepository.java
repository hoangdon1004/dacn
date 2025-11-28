package com.project.toeicmvp.repository;

import com.project.toeicmvp.entity.Exam;
import com.project.toeicmvp.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface ExamRepository extends JpaRepository<Exam, Long> {
    List<Exam> findByUserOrderByCreatedAtDesc(User user);
    
    Optional<Exam> findByExamIdAndUser(Long examId, User user);
    
    @Query("SELECT e FROM Exam e WHERE e.user = :user AND e.createdAt BETWEEN :startDate AND :endDate ORDER BY e.createdAt DESC")
    List<Exam> findByUserAndDateRange(@Param("user") User user, @Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);
    
    @Query("SELECT AVG(e.totalScore) FROM Exam e WHERE e.user = :user")
    Double getAverageScoreByUser(@Param("user") User user);
    
    @Query("SELECT AVG(e.vocabScore) FROM Exam e WHERE e.user = :user")
    Double getAverageVocabScoreByUser(@Param("user") User user);
    
    @Query("SELECT AVG(e.grammarScore) FROM Exam e WHERE e.user = :user")
    Double getAverageGrammarScoreByUser(@Param("user") User user);
    
    @Query("SELECT AVG(e.readingScore) FROM Exam e WHERE e.user = :user")
    Double getAverageReadingScoreByUser(@Param("user") User user);
    
    // Search methods for admin
    @Query("SELECT e FROM Exam e JOIN e.user u WHERE LOWER(u.email) LIKE LOWER(CONCAT('%', :keyword, '%')) ORDER BY e.createdAt DESC")
    Page<Exam> findByUserEmailContainingIgnoreCase(@Param("keyword") String keyword, Pageable pageable);
}
