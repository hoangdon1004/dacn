package com.project.toeicmvp.util;

import com.project.toeicmvp.entity.Question;
import com.project.toeicmvp.repository.QuestionRepository;
import org.springframework.stereotype.Component;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

@Component
public class AdaptiveAlgorithm {
    private final QuestionRepository questionRepository;

    public AdaptiveAlgorithm(QuestionRepository questionRepository) {
        this.questionRepository = questionRepository;
    }

    /**
     * Sinh bài luyện tập dựa trên kỹ năng yếu ≥70%
     * @param weakSkills Map<SkillType, errorRate> nếu errorRate >= 70% thì là yếu
     * @param count số câu cần sinh (20-30)
     * @return danh sách câu hỏi 
     */
    public List<Question> generateAdaptiveExercise(Map<SkillType, Double> weakSkills, int count) {
        List<Question> selectedQuestions = new ArrayList<>();
        Random random = new Random();
        
        int countPerSkill = count / weakSkills.size();
        
        for (SkillType skill : weakSkills.keySet()) {
            double errorRate = weakSkills.get(skill);
            
            // Nếu kỹ năng yếu, tăng xác suất chọn câu từ kỹ năng này
            if (errorRate >= 70) {
                int questionsForThisSkill = (int) (countPerSkill * (errorRate / 100.0));
                questionsForThisSkill = Math.max(questionsForThisSkill, 3); // Tối thiểu 3 câu
                
                List<Question> skillQuestions = questionRepository.findBySkillTypeAndIsDeletedFalse(skill);
                
                for (int i = 0; i < questionsForThisSkill && i < skillQuestions.size(); i++) {
                    int randomIdx = random.nextInt(skillQuestions.size());
                    Question q = skillQuestions.get(randomIdx);
                    if (!selectedQuestions.contains(q)) {
                        selectedQuestions.add(q);
                    }
                }
            }
        }
        
        // Lấp đầy phần còn lại với câu hỏi ngẫu nhiên
        if (selectedQuestions.size() < count) {
            int remaining = count - selectedQuestions.size();
            List<Question> randomQuestions = questionRepository.findRandomQuestions(remaining);
            for (Question q : randomQuestions) {
                if (!selectedQuestions.contains(q)) {
                    selectedQuestions.add(q);
                }
            }
        }
        
        return selectedQuestions.subList(0, Math.min(selectedQuestions.size(), count));
    }

    /**
     * Phân tích kỹ năng yếu từ kết quả thi
     * @param skillScores Map<SkillType, tỷ lệ đúng %> 
     * @return Map<SkillType, errorRate%>
     */
    public Map<SkillType, Double> analyzeWeakSkills(Map<SkillType, Double> skillScores) {
        Map<SkillType, Double> weakSkills = new HashMap<>();
        
        for (SkillType skill : SkillType.values()) {
            Double accuracy = skillScores.getOrDefault(skill, 0.0);
            double errorRate = 100 - accuracy;
            
            if (errorRate >= 70) { // Nếu lỗi >= 70%
                weakSkills.put(skill, errorRate);
            }
        }
        
        return weakSkills.isEmpty() ? Map.of(SkillType.VOCABULARY, 70.0) : weakSkills;
    }
}
