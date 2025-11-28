package com.project.toeicmvp.repository;

import com.project.toeicmvp.entity.AdaptiveExercise;
import com.project.toeicmvp.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface AdaptiveExerciseRepository extends JpaRepository<AdaptiveExercise, Long> {
    List<AdaptiveExercise> findByUserOrderByCreatedAtDesc(User user);
    
    Optional<AdaptiveExercise> findByExerciseIdAndUser(Long exerciseId, User user);
    
    @Query("SELECT AVG(ae.totalScore) FROM AdaptiveExercise ae WHERE ae.user = :user")
    Double getAverageScoreByUser(@Param("user") User user);
}
