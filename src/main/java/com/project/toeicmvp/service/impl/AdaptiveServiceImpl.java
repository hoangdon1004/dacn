package com.project.toeicmvp.service.impl;

import com.project.toeicmvp.dto.AdaptiveExerciseDTO;
import com.project.toeicmvp.dto.QuestionDTO;
import com.project.toeicmvp.entity.AdaptiveAnswer;
import com.project.toeicmvp.entity.AdaptiveExercise;
import com.project.toeicmvp.entity.Question;
import com.project.toeicmvp.entity.User;
import com.project.toeicmvp.repository.AdaptiveAnswerRepository;
import com.project.toeicmvp.repository.AdaptiveExerciseRepository;
import com.project.toeicmvp.repository.ExamAnswerRepository;
import com.project.toeicmvp.repository.QuestionRepository;
import com.project.toeicmvp.service.AdaptiveService;
import com.project.toeicmvp.util.SkillType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class AdaptiveServiceImpl implements AdaptiveService {

    @Autowired
    private AdaptiveExerciseRepository adaptiveExerciseRepository;

    @Autowired
    private AdaptiveAnswerRepository adaptiveAnswerRepository;

    @Autowired
    private QuestionRepository questionRepository;

    @Autowired
    private ExamAnswerRepository examAnswerRepository;

    // --- 1. TẠO BÀI TẬP MỚI ---
    @Override
    @Transactional
    public AdaptiveExerciseDTO createAdaptiveExercise(User user) {
        // 1. Phân tích điểm yếu
        List<Object[]> weakSkills = examAnswerRepository.findWeakestSkillsByUser(user.getUserId());
        String weakSkill = null;
        if (weakSkills != null && !weakSkills.isEmpty() && weakSkills.get(0)[0] != null) {
            weakSkill = weakSkills.get(0)[0].toString();
        }

        List<Question> questions = new ArrayList<>();
        int totalQuestions = 20;

        if (weakSkill != null) {
            int weakCount = (int) (totalQuestions * 0.7);
            int randomCount = totalQuestions - weakCount;

            try {
                // Lấy câu hỏi theo kỹ năng yếu (bao gồm câu PRIVATE của chính User)
                List<Question> weakQuestions = questionRepository.findRandomBySkillTypeForUser(SkillType.valueOf(weakSkill).name(), user.getUserId(), weakCount);
                questions.addAll(weakQuestions);
                
                if (weakQuestions.size() < weakCount) {
                    randomCount += (weakCount - weakQuestions.size());
                }
            } catch (IllegalArgumentException e) {
                randomCount = totalQuestions;
            }
            
            if (randomCount > 0) {
                List<Question> randomQuestions = questionRepository.findRandomQuestionsForUser(user.getUserId(), randomCount);
                questions.addAll(randomQuestions);
            }
        } else {
            // Người mới -> Lấy ngẫu nhiên
            questions = questionRepository.findRandomQuestionsForUser(user.getUserId(), totalQuestions);
        }

        // Fallback nếu rỗng
        if (questions.isEmpty()) {
            questions = questionRepository.findRandomQuestionsForUser(user.getUserId(), totalQuestions);
            if (questions.isEmpty()) {
                 throw new RuntimeException("Ngân hàng câu hỏi đang trống.");
            }
        }
        
        questions = questions.stream().distinct().collect(Collectors.toList());
        Collections.shuffle(questions);

        // 2. Tạo bài tập mới
        AdaptiveExercise exercise = new AdaptiveExercise();
        exercise.setUser(user);
        exercise.setCreatedAt(LocalDateTime.now());
        exercise.setTotalScore(0);
        
        AdaptiveExercise saved = adaptiveExerciseRepository.save(exercise);

        // 3. Trả về DTO
        AdaptiveExerciseDTO dto = new AdaptiveExerciseDTO();
        dto.setExerciseId(saved.getExerciseId());
        dto.setCreatedAt(saved.getCreatedAt());
        dto.setQuestions(questions.stream().map(this::convertToQuestionDTO).collect(Collectors.toList()));

        return dto;
    }

    // --- 2. NỘP BÀI ---
    @Override
    @Transactional
    public AdaptiveExerciseDTO submitAdaptiveExercise(Long exerciseId, Map<Long, String> answers, User user) {
        AdaptiveExercise exercise = adaptiveExerciseRepository.findById(exerciseId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy bài tập"));

        if (!exercise.getUser().getUserId().equals(user.getUserId())) {
             throw new RuntimeException("Bạn không có quyền nộp bài tập này");
        }

        int totalCorrect = 0;
        List<AdaptiveAnswer> savedAnswers = new ArrayList<>();

        List<Question> questions = questionRepository.findAllById(answers.keySet());
        Map<Long, Question> questionMap = questions.stream()
                .collect(Collectors.toMap(Question::getQuestionId, q -> q));

        for (Map.Entry<Long, String> entry : answers.entrySet()) {
            Long qId = entry.getKey();
            String userOpt = entry.getValue();
            
            // --- SỬA ĐOẠN NÀY ---
            // Null Check và Trim để an toàn tuyệt đối
            String cleanUserOpt = (userOpt != null) ? userOpt.trim().toUpperCase() : "";
            
            Question q = questionMap.get(qId);
            
            if (q != null) {
                String cleanCorrectOpt = (q.getCorrectOption() != null) ? q.getCorrectOption().trim().toUpperCase() : "";
                
                // So sánh chuỗi đã làm sạch
                boolean isCorrect = cleanUserOpt.equals(cleanCorrectOpt);
                
                if (isCorrect) totalCorrect++;

                AdaptiveAnswer ans = new AdaptiveAnswer();
                ans.setAdaptiveExercise(exercise);
                ans.setQuestion(q);
                ans.setSelectedOption(cleanUserOpt); // Lưu bản sạch
                ans.setIsCorrect(isCorrect);
                ans.setExplanation(q.getExplanation());
                
                savedAnswers.add(ans);
                
                // Debug log (Nếu cần kiểm tra console)
                // System.out.println("Q: " + qId + " | User: " + cleanUserOpt + " | Correct: " + cleanCorrectOpt + " -> " + isCorrect);
            }
        }

        adaptiveAnswerRepository.saveAll(savedAnswers);

        // Cập nhật điểm
        int totalQ = savedAnswers.size();
        // Tính điểm trên thang 100
        int score = (totalQ > 0) ? (int)((double)totalCorrect / totalQ * 100) : 0;
        
        exercise.setTotalScore(score); 
        adaptiveExerciseRepository.save(exercise);

        AdaptiveExerciseDTO result = new AdaptiveExerciseDTO();
        result.setExerciseId(exercise.getExerciseId());
        result.setTotalScore(exercise.getTotalScore());
        result.setQuestionCount(totalQ);
        result.setAccuracy((totalQ > 0) ? (double) totalCorrect / totalQ * 100 : 0);
        
        return result;
    }

    // --- 3. LỊCH SỬ ---
    @Override
    public List<AdaptiveExerciseDTO> getAdaptiveHistory(User user) {
        List<AdaptiveExercise> exercises = adaptiveExerciseRepository.findByUserOrderByCreatedAtDesc(user);
        return exercises.stream().map(e -> {
            AdaptiveExerciseDTO dto = new AdaptiveExerciseDTO();
            dto.setExerciseId(e.getExerciseId());
            dto.setTotalScore(e.getTotalScore());
            dto.setCreatedAt(e.getCreatedAt());
            return dto;
        }).collect(Collectors.toList());
    }

    // --- HELPER: QUAN TRỌNG NHẤT CHO INSTANT FEEDBACK ---
    private QuestionDTO convertToQuestionDTO(Question q) {
        QuestionDTO dto = new QuestionDTO();
        dto.setQuestionId(q.getQuestionId());
        dto.setContent(q.getContent());
        dto.setOptionA(q.getOptionA());
        dto.setOptionB(q.getOptionB());
        dto.setOptionC(q.getOptionC());
        dto.setOptionD(q.getOptionD());
        dto.setSkillType(q.getSkillType());

        // === CHÌA KHÓA CỦA TÍNH NĂNG ===
        // Gửi đáp án đúng và giải thích xuống Client để JS xử lý hiển thị ngay lập tức
        dto.setCorrectOption(q.getCorrectOption()); 
        dto.setExplanation(q.getExplanation()); 
        // ================================
        
        return dto;
    }
}