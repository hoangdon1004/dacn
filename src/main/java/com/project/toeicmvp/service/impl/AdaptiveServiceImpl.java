package com.project.toeicmvp.service.impl;

import com.project.toeicmvp.dto.AdaptiveExerciseDTO;
import com.project.toeicmvp.dto.QuestionDTO; // Import QuestionDTO
import com.project.toeicmvp.entity.AdaptiveAnswer;
import com.project.toeicmvp.entity.AdaptiveExercise;
import com.project.toeicmvp.entity.Question;
import com.project.toeicmvp.entity.User;
import com.project.toeicmvp.repository.AdaptiveAnswerRepository;
import com.project.toeicmvp.repository.AdaptiveExerciseRepository;
import com.project.toeicmvp.repository.ExamAnswerRepository; // Import Repository này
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

    // --- 1. TẠO BÀI TẬP MỚI (Logic quan trọng) ---
    @Override
    @Transactional
    public AdaptiveExerciseDTO createAdaptiveExercise(User user) {
        // 1. Phân tích điểm yếu (Lấy 1 kỹ năng sai nhiều nhất của user này)
        // Lưu ý: Cần đảm bảo examAnswerRepository có hàm findWeakestSkillsByUser trả về List<Object[]>
        List<Object[]> weakSkills = examAnswerRepository.findWeakestSkillsByUser(user.getUserId());
        
        String weakSkill = null;
        if (!weakSkills.isEmpty()) {
            // Object[]: [SkillType, Count]
            Object skillObj = weakSkills.get(0)[0];
            if (skillObj != null) {
                weakSkill = skillObj.toString();
            }
        }

        List<Question> questions = new ArrayList<>();
        int totalQuestions = 20; // Số câu cho bài luyện tập

        if (weakSkill != null) {
            // Logic Adaptive: 70% Yếu + 30% Ngẫu nhiên
            int weakCount = (int) (totalQuestions * 0.7);
            int randomCount = totalQuestions - weakCount;

            try {
                SkillType type = SkillType.valueOf(weakSkill); // Chuyển String sang Enum
                
                // Lấy câu hỏi theo kỹ năng yếu
                // Lưu ý: Cần đảm bảo questionRepository có hàm findRandomBySkillType(SkillType, int)
                List<Question> weakQuestions = questionRepository.findRandomBySkillType(type.name(), weakCount);
                questions.addAll(weakQuestions);
                
                // Nếu không đủ câu yếu, phần thiếu sẽ được bù vào randomCount
                if (weakQuestions.size() < weakCount) {
                    randomCount += (weakCount - weakQuestions.size());
                }
            } catch (IllegalArgumentException e) {
                // Skill name sai hoặc lỗi convert, bỏ qua và lấy full random
                randomCount = totalQuestions;
            }
            
            // Lấy thêm câu ngẫu nhiên cho đủ số lượng
            if (randomCount > 0) {
                List<Question> randomQuestions = questionRepository.findRandomQuestions(randomCount);
                questions.addAll(randomQuestions);
            }
        } else {
            // Người mới (Chưa có lịch sử sai) -> Lấy 100% ngẫu nhiên
            questions = questionRepository.findRandomQuestions(totalQuestions);
        }

        // --- KIỂM TRA QUAN TRỌNG & FALLBACK ---
        if (questions.isEmpty()) {
            // Fallback cuối cùng: Cố gắng lấy mọi câu hỏi có thể (kể cả đã xóa mềm nếu cần, nhưng ở đây ta lấy active)
            questions = questionRepository.findRandomQuestions(totalQuestions);
            
            if (questions.isEmpty()) {
                 // Nếu vẫn rỗng -> DB thật sự không có câu hỏi nào
                 throw new RuntimeException("Ngân hàng câu hỏi đang trống. Vui lòng liên hệ Admin nạp thêm câu hỏi.");
            }
        }
        
        // Loại bỏ trùng lặp (đề phòng query random bị trùng hoặc logic lấy bị lặp)
        questions = questions.stream().distinct().collect(Collectors.toList());
        
        // Trộn ngẫu nhiên thứ tự câu hỏi
        Collections.shuffle(questions);

        // 2. Tạo record bài tập mới trong DB
        AdaptiveExercise exercise = new AdaptiveExercise();
        exercise.setUser(user);
        exercise.setCreatedAt(LocalDateTime.now());
        exercise.setTotalScore(0);
        
        AdaptiveExercise saved = adaptiveExerciseRepository.save(exercise); // Sửa tên biến repository cho đúng

        // 3. Trả về DTO cho Frontend
        AdaptiveExerciseDTO dto = new AdaptiveExerciseDTO();
        dto.setExerciseId(saved.getExerciseId());
        dto.setCreatedAt(saved.getCreatedAt());
        // Convert List<Question> sang List<QuestionDTO>
        dto.setQuestions(questions.stream().map(this::convertToQuestionDTO).collect(Collectors.toList()));

        return dto;
    }

    // --- 2. NỘP BÀI ---
    @Override
    @Transactional
    public AdaptiveExerciseDTO submitAdaptiveExercise(Long exerciseId, Map<Long, String> answers, User user) {
        AdaptiveExercise exercise = adaptiveExerciseRepository.findById(exerciseId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy bài tập"));

        // Kiểm tra quyền sở hữu (Security)
        if (!exercise.getUser().getUserId().equals(user.getUserId())) {
             throw new RuntimeException("Bạn không có quyền nộp bài tập này");
        }

        int totalCorrect = 0;
        List<AdaptiveAnswer> savedAnswers = new ArrayList<>();

        // Lấy thông tin câu hỏi từ DB để check đáp án đúng
        List<Question> questions = questionRepository.findAllById(answers.keySet());
        Map<Long, Question> questionMap = questions.stream()
                .collect(Collectors.toMap(Question::getQuestionId, q -> q));

        for (Map.Entry<Long, String> entry : answers.entrySet()) {
            Long qId = entry.getKey();
            String userOpt = entry.getValue();
            Question q = questionMap.get(qId);
            
            if (q != null) {
                boolean isCorrect = userOpt.equalsIgnoreCase(q.getCorrectOption());
                if (isCorrect) totalCorrect++;

                AdaptiveAnswer ans = new AdaptiveAnswer();
                ans.setAdaptiveExercise(exercise);
                ans.setQuestion(q);
                ans.setSelectedOption(userOpt);
                ans.setIsCorrect(isCorrect);
                ans.setExplanation(q.getExplanation()); // Lưu giải thích
                
                savedAnswers.add(ans);
            }
        }

        adaptiveAnswerRepository.saveAll(savedAnswers);

        // Cập nhật điểm
        // Giả sử thang điểm 100, chia đều cho số câu thực tế làm
        int totalQ = savedAnswers.size();
        int score = (totalQ > 0) ? (int)((double)totalCorrect / totalQ * 100) : 0;
        
        exercise.setTotalScore(score); 
        adaptiveExerciseRepository.save(exercise);

        // Trả về kết quả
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
        // Lấy danh sách bài tập của user, sắp xếp mới nhất trước
        List<AdaptiveExercise> exercises = adaptiveExerciseRepository.findByUserOrderByCreatedAtDesc(user);
        
        return exercises.stream().map(e -> {
            AdaptiveExerciseDTO dto = new AdaptiveExerciseDTO();
            dto.setExerciseId(e.getExerciseId());
            dto.setTotalScore(e.getTotalScore());
            dto.setCreatedAt(e.getCreatedAt());
            // Có thể tính thêm accuracy nếu cần, hoặc lưu sẵn trong DB
            return dto;
        }).collect(Collectors.toList());
    }

    // --- HELPER: CONVERT Question -> QuestionDTO ---
    private QuestionDTO convertToQuestionDTO(Question q) {
        QuestionDTO dto = new QuestionDTO();
        dto.setQuestionId(q.getQuestionId());
        dto.setContent(q.getContent());
        dto.setOptionA(q.getOptionA());
        dto.setOptionB(q.getOptionB());
        dto.setOptionC(q.getOptionC());
        dto.setOptionD(q.getOptionD());
        // Không gửi correctOption về Client khi làm bài để tránh lộ đề
        // dto.setCorrectOption(q.getCorrectOption()); 
        dto.setSkillType(q.getSkillType());
        // Không gửi explanation khi làm bài
        return dto;
    }
    
    // (Bỏ hàm generateAdaptiveExercise thừa vì logic đã gộp vào createAdaptiveExercise)
}