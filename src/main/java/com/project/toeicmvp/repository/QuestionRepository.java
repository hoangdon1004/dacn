package com.project.toeicmvp.repository;

import com.project.toeicmvp.entity.Question;
import com.project.toeicmvp.entity.User;
import com.project.toeicmvp.util.QuestionStatus;
import com.project.toeicmvp.util.SkillType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface QuestionRepository extends JpaRepository<Question, Long> {
    
    // Tìm các câu chưa xóa (Dùng cho trang quản lý)
    List<Question> findByIsDeletedFalse();
    
    // Tìm theo kỹ năng (Dùng cho API getBySkill)
    List<Question> findBySkillTypeAndIsDeletedFalse(SkillType skillType);
    
    // --- CẬP NHẬT: DÙNG NATIVE QUERY CHO RANDOM (MySQL) ---
    
    // 1. Lấy ngẫu nhiên theo kỹ năng (chỉ câu APPROVED hoặc cũ chưa có status)
    @Query(value = "SELECT * FROM questions WHERE skill_type = :skillType AND is_deleted = false AND (status = 'APPROVED' OR status IS NULL) ORDER BY RAND() LIMIT :limit", nativeQuery = true)
    List<Question> findRandomBySkillType(@Param("skillType") String skillType, @Param("limit") int limit);

    // 1b. Lấy ngẫu nhiên theo kỹ năng cho User (gồm câu chung APPROVED + câu PRIVATE/PENDING của chính User)
    @Query(value = "SELECT * FROM questions WHERE skill_type = :skillType AND is_deleted = false AND (status = 'APPROVED' OR status IS NULL OR (status IN ('PRIVATE', 'PENDING') AND created_by = :userId)) ORDER BY RAND() LIMIT :limit", nativeQuery = true)
    List<Question> findRandomBySkillTypeForUser(@Param("skillType") String skillType, @Param("userId") Long userId, @Param("limit") int limit);

    // 2. Lấy ngẫu nhiên bất kỳ (chỉ câu APPROVED)
    @Query(value = "SELECT * FROM questions WHERE is_deleted = false AND (status = 'APPROVED' OR status IS NULL) ORDER BY RAND() LIMIT :limit", nativeQuery = true)
    List<Question> findRandomQuestions(@Param("limit") int limit);

    // 2b. Lấy ngẫu nhiên cho User (gồm câu chung APPROVED + câu PRIVATE/PENDING của chính User)
    @Query(value = "SELECT * FROM questions WHERE is_deleted = false AND (status = 'APPROVED' OR status IS NULL OR (status IN ('PRIVATE', 'PENDING') AND created_by = :userId)) ORDER BY RAND() LIMIT :limit", nativeQuery = true)
    List<Question> findRandomQuestionsForUser(@Param("userId") Long userId, @Param("limit") int limit);

    List<Question> findByStatusAndIsDeletedFalse(QuestionStatus status);
    
    // -------------------------------------------------------

    // Đếm số câu theo kỹ năng
    @Query("SELECT COUNT(q) FROM Question q WHERE q.skillType = :skillType AND q.isDeleted = false")
    Integer countBySkillType(@Param("skillType") SkillType skillType);
    
    // Tìm kiếm (Dùng cho Search bar)
    @Query("SELECT q FROM Question q WHERE q.content LIKE CONCAT('%', :keyword, '%') AND q.isDeleted = false")
    List<Question> searchByKeyword(@Param("keyword") String keyword);

    // --- THÊM HÀM NÀY ---
    // Kiểm tra xem có câu hỏi nào trùng nội dung không (trả về true/false)
    boolean existsByContent(String content);
    // --- THÊM HÀM NÀY ---
    // Tìm câu hỏi của một User cụ thể (chưa bị xóa)
    List<Question> findByCreatedByAndIsDeletedFalse(User user);
}