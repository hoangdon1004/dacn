package com.project.toeicmvp.service;

import com.project.toeicmvp.dto.AdaptiveExerciseDTO;
import com.project.toeicmvp.entity.Question; // Sửa lỗi List<Question>
import com.project.toeicmvp.entity.User;
import com.project.toeicmvp.util.SkillType; // Sửa lỗi Map<SkillType...>

import java.util.List;
import java.util.Map;

public interface AdaptiveService {

    // Tạo bài luyện tập mới (không cần tham số đầu vào phức tạp, tự lấy lịch sử)
    AdaptiveExerciseDTO createAdaptiveExercise(User user);



    // Nộp bài
    AdaptiveExerciseDTO submitAdaptiveExercise(Long exerciseId, Map<Long, String> answers, User user);

    // Lấy lịch sử
    List<AdaptiveExerciseDTO> getAdaptiveHistory(User user);
}