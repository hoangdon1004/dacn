package com.project.toeicmvp.repository;

import com.project.toeicmvp.entity.AdaptiveAnswer;
import com.project.toeicmvp.entity.AdaptiveExercise;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface AdaptiveAnswerRepository extends JpaRepository<AdaptiveAnswer, Long> {
    List<AdaptiveAnswer> findByAdaptiveExercise(AdaptiveExercise adaptiveExercise);
    
    @Query("SELECT COUNT(aa) FROM AdaptiveAnswer aa WHERE aa.adaptiveExercise = :exercise AND aa.isCorrect = true")
    Integer countCorrectAnswers(@Param("exercise") AdaptiveExercise exercise);
    
    @Query("SELECT aa FROM AdaptiveAnswer aa WHERE aa.adaptiveExercise = :exercise AND aa.isCorrect = false")
    List<AdaptiveAnswer> findIncorrectAnswers(@Param("exercise") AdaptiveExercise exercise);
}
