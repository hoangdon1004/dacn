package com.project.toeicmvp.repository;

import com.project.toeicmvp.entity.Question;
import com.project.toeicmvp.util.SkillType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface QuestionRepository extends JpaRepository<Question, Long> {
    List<Question> findByIsDeletedFalse();
    
    List<Question> findBySkillTypeAndIsDeletedFalse(SkillType skillType);
    
    @Query("SELECT q FROM Question q WHERE q.skillType = :skillType AND q.isDeleted = false ORDER BY RAND() LIMIT :limit")
    List<Question> findRandomBySkillType(@Param("skillType") SkillType skillType, @Param("limit") int limit);
    
    @Query("SELECT q FROM Question q WHERE q.isDeleted = false ORDER BY RAND() LIMIT :limit")
    List<Question> findRandomQuestions(@Param("limit") int limit);
    
    @Query("SELECT COUNT(q) FROM Question q WHERE q.skillType = :skillType AND q.isDeleted = false")
    Integer countBySkillType(@Param("skillType") SkillType skillType);
    
    @Query("SELECT q FROM Question q WHERE q.content LIKE CONCAT('%', :keyword, '%') AND q.isDeleted = false")
    List<Question> searchByKeyword(@Param("keyword") String keyword);
}
