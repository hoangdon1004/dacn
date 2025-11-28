package com.project.toeicmvp.service;

import com.project.toeicmvp.entity.AdaptiveExercise;
import com.project.toeicmvp.entity.AdaptiveAnswer;
import com.project.toeicmvp.entity.ExamAnswer;
import com.project.toeicmvp.entity.Question;
import com.project.toeicmvp.entity.User;
import com.project.toeicmvp.dto.AdaptiveExerciseDTO;
import com.project.toeicmvp.repository.AdaptiveExerciseRepository;
import com.project.toeicmvp.repository.AdaptiveAnswerRepository;
import com.project.toeicmvp.util.AdaptiveAlgorithm;
import com.project.toeicmvp.util.SkillType;
import com.project.toeicmvp.util.ValidationException;
import com.project.toeicmvp.util.ScoreCalculator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class AdaptiveService {
    @Autowired
    private AdaptiveExerciseRepository adaptiveExerciseRepository;
    
    @Autowired
    private AdaptiveAnswerRepository adaptiveAnswerRepository;
    
    @Autowired
    private AdaptiveAlgorithm adaptiveAlgorithm;
    
    @Autowired
    private ScoreCalculator scoreCalculator;
    
    /**
     * Sinh bài luyện tập adaptive dựa trên bài thi gần nhất
     */
    @Transactional
    public List<Question> generateAdaptiveExercise(User user, Map<SkillType, Double> skillAccuracies) {
        // Phân tích kỹ năng yếu
        Map<SkillType, Double> weakSkills = adaptiveAlgorithm.analyzeWeakSkills(skillAccuracies);
        
        // Sinh bài (20-30 câu)
        int count = 25;
        List<Question> questions = adaptiveAlgorithm.generateAdaptiveExercise(weakSkills, count);
        
        // Tạo bài luyện tập
        AdaptiveExercise exercise = new AdaptiveExercise();
        exercise.setUser(user);
        exercise.setCreatedAt(LocalDateTime.now());
        adaptiveExerciseRepository.save(exercise);
        
        return questions;
    }
    
    /**
     * Nộp bài luyện tập adaptive
     */
    @Transactional
    public AdaptiveExerciseDTO submitAdaptiveExercise(Long exerciseId, Map<Long, String> answers, User user) {
        AdaptiveExercise exercise = adaptiveExerciseRepository.findByExerciseIdAndUser(exerciseId, user)
            .orElseThrow(() -> new ValidationException("Bài luyện tập không tồn tại"));
        
        List<AdaptiveAnswer> adaptiveAnswers = new java.util.ArrayList<>();
        
        // Tạo AdaptiveAnswer cho từng câu
        for (Map.Entry<Long, String> entry : answers.entrySet()) {
            Long questionId = entry.getKey();
            String selectedOption = entry.getValue();
            
            // Lấy câu hỏi từ database
            Question question = new Question();
            question.setQuestionId(questionId);
            
            AdaptiveAnswer adaptiveAnswer = new AdaptiveAnswer();
            adaptiveAnswer.setAdaptiveExercise(exercise);
            adaptiveAnswer.setQuestion(question);
            adaptiveAnswer.setSelectedOption(selectedOption);
            
            adaptiveAnswers.add(adaptiveAnswerRepository.save(adaptiveAnswer));
        }
        
        // Tính điểm
        Map<String, Integer> scores = scoreCalculator.calculateScores(adaptiveAnswers.stream()
            .map(aa -> {
                // Chuyển đổi để tính điểm
                ExamAnswer temp = new ExamAnswer();
                temp.setQuestion(aa.getQuestion());
                temp.setSelectedOption(aa.getSelectedOption());
                return temp;
            })
            .collect(Collectors.toList()));
        
        exercise.setTotalScore(scores.get("totalScore"));
        adaptiveExerciseRepository.save(exercise);
        
        int correct = (int) adaptiveAnswers.stream()
            .filter(a -> a.getIsCorrect() != null && a.getIsCorrect()).count();
        double accuracy = adaptiveAnswers.isEmpty() ? 0 : (correct * 100.0) / adaptiveAnswers.size();
        
        return new AdaptiveExerciseDTO(
            exercise.getExerciseId(),
            exercise.getTotalScore(),
            exercise.getCreatedAt(),
            adaptiveAnswers.size(),
            accuracy
        );
    }
    
    /**
     * Lấy lịch sử bài luyện tập
     */
    public List<AdaptiveExerciseDTO> getAdaptiveHistory(User user) {
        return adaptiveExerciseRepository.findByUserOrderByCreatedAtDesc(user)
            .stream()
            .map(e -> {
                List<AdaptiveAnswer> answers = adaptiveAnswerRepository.findByAdaptiveExercise(e);
                int correct = (int) answers.stream()
                    .filter(a -> a.getIsCorrect() != null && a.getIsCorrect()).count();
                double accuracy = answers.isEmpty() ? 0 : (correct * 100.0) / answers.size();
                
                return new AdaptiveExerciseDTO(
                    e.getExerciseId(),
                    e.getTotalScore(),
                    e.getCreatedAt(),
                    answers.size(),
                    accuracy
                );
            })
            .collect(Collectors.toList());
    }
}
