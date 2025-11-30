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
    
    // 1. Lấy danh sách bài thi của một User cụ thể (Mới nhất lên đầu)
    List<Exam> findByUserOrderByCreatedAtDesc(User user);

    // 2. Tìm bài thi cụ thể của User (Dùng để check quyền xem kết quả)
    Optional<Exam> findByExamIdAndUser(Long examId, User user);

    // 3. --- QUAN TRỌNG: Hàm tìm kiếm cho Admin (Fix lỗi Compile) ---
    // Tìm các bài thi mà email của người làm có chứa từ khóa (Phân trang)
    Page<Exam> findByUserEmailContainingIgnoreCase(String email, Pageable pageable);

    // 4. --- CÁC HÀM THỐNG KÊ (Dùng cho Biểu đồ tiến bộ) ---

    @Query("SELECT AVG(e.totalScore) FROM Exam e WHERE e.user = :user")
    Double getAverageScoreByUser(@Param("user") User user);

    @Query("SELECT AVG(e.vocabScore) FROM Exam e WHERE e.user = :user")
    Double getAverageVocabScoreByUser(@Param("user") User user);

    @Query("SELECT AVG(e.grammarScore) FROM Exam e WHERE e.user = :user")
    Double getAverageGrammarScoreByUser(@Param("user") User user);

    @Query("SELECT AVG(e.readingScore) FROM Exam e WHERE e.user = :user")
    Double getAverageReadingScoreByUser(@Param("user") User user);

    // Lấy danh sách bài thi trong khoảng thời gian (để vẽ biểu đồ theo ngày)
    @Query("SELECT e FROM Exam e WHERE e.user = :user AND e.createdAt BETWEEN :startDate AND :endDate ORDER BY e.createdAt ASC")
    List<Exam> findByUserAndDateRange(@Param("user") User user, 
                                      @Param("startDate") LocalDateTime startDate, 
                                      @Param("endDate") LocalDateTime endDate);
}