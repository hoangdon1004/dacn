package com.project.toeicmvp.util;

import com.project.toeicmvp.entity.ExamAnswer;
import com.project.toeicmvp.entity.Question;
import com.project.toeicmvp.dto.AnswerDetailDTO;
import com.project.toeicmvp.dto.ScoreAnalysisDTO;
import com.project.toeicmvp.dto.SkillAnalysisDTO;
import org.springframework.stereotype.Component;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.stream.Collectors;

@Component
public class ScoreCalculator {
    
    /**
     * Tính điểm tổng và theo từng kỹ năng
     */
    public Map<String, Integer> calculateScores(List<ExamAnswer> answers) {
        Map<String, Integer> scores = new HashMap<>();
        
        int totalCorrect = 0;
        int vocabCorrect = 0, vocabTotal = 0;
        int grammarCorrect = 0, grammarTotal = 0;
        int readingCorrect = 0, readingTotal = 0;
        
        for (ExamAnswer answer : answers) {
            if (answer.getIsCorrect() != null && answer.getIsCorrect()) {
                totalCorrect++;
            }
            
            SkillType skillType = answer.getQuestion().getSkillType();
            if (skillType == SkillType.VOCABULARY) {
                vocabTotal++;
                if (answer.getIsCorrect() != null && answer.getIsCorrect()) vocabCorrect++;
            } else if (skillType == SkillType.GRAMMAR) {
                grammarTotal++;
                if (answer.getIsCorrect() != null && answer.getIsCorrect()) grammarCorrect++;
            } else if (skillType == SkillType.READING) {
                readingTotal++;
                if (answer.getIsCorrect() != null && answer.getIsCorrect()) readingCorrect++;
            }
        }
        
        // Chuyển đổi sang thang điểm 100
        int totalScore = answers.isEmpty() ? 0 : (totalCorrect * 100) / answers.size();
        int vocabScore = vocabTotal == 0 ? 0 : (vocabCorrect * 100) / vocabTotal;
        int grammarScore = grammarTotal == 0 ? 0 : (grammarCorrect * 100) / grammarTotal;
        int readingScore = readingTotal == 0 ? 0 : (readingCorrect * 100) / readingTotal;
        
        scores.put("totalScore", totalScore);
        scores.put("vocabScore", vocabScore);
        scores.put("grammarScore", grammarScore);
        scores.put("readingScore", readingScore);
        
        return scores;
    }
    
    /**
     * Phân tích chi tiết lỗi sai
     */
    public ScoreAnalysisDTO analyzeAnswers(List<ExamAnswer> answers) {
        ScoreAnalysisDTO analysis = new ScoreAnalysisDTO();
        
        // Tính accuracy
        int correct = (int) answers.stream().filter(a -> a.getIsCorrect() != null && a.getIsCorrect()).count();
        double accuracy = answers.isEmpty() ? 0 : (correct * 100.0) / answers.size();
        analysis.setAccuracy(accuracy);
        
        // Phân tích từng kỹ năng
        Map<SkillType, List<ExamAnswer>> bySkill = answers.stream()
            .collect(Collectors.groupingBy(a -> a.getQuestion().getSkillType()));
        
        List<SkillAnalysisDTO> skillAnalysis = bySkill.entrySet().stream()
            .map(entry -> {
                SkillType skill = entry.getKey();
                List<ExamAnswer> skillAnswers = entry.getValue();
                int skillCorrect = (int) skillAnswers.stream()
                    .filter(a -> a.getIsCorrect() != null && a.getIsCorrect()).count();
                double skillAccuracy = (skillCorrect * 100.0) / skillAnswers.size();
                
                String status;
                if (skillAccuracy >= 80) {
                    status = "EXCELLENT";
                } else if (skillAccuracy >= 60) {
                    status = "GOOD";
                } else {
                    status = "NEED_IMPROVEMENT";
                }
                
                return new SkillAnalysisDTO(skill, skillCorrect, skillAnswers.size(), skillAccuracy, status);
            })
            .sorted((a, b) -> Double.compare(a.getAccuracy(), b.getAccuracy()))
            .collect(Collectors.toList());
        
        analysis.setSkillAnalysis(skillAnalysis);
        
        // Tìm kỹ năng yếu nhất
        if (!skillAnalysis.isEmpty()) {
            SkillAnalysisDTO weakest = skillAnalysis.get(0);
            analysis.setWeakestSkill(weakest.getSkillType());
            analysis.setWeakestSkillAccuracy(weakest.getAccuracy());
        }
        
        return analysis;
    }
    
    /**
     * Chuyển ExamAnswer thành AnswerDetailDTO
     */
    public AnswerDetailDTO convertToAnswerDetail(ExamAnswer answer) {
        Question q = answer.getQuestion();
        return new AnswerDetailDTO(
            q.getQuestionId(),
            q.getContent(),
            answer.getSelectedOption(),
            q.getCorrectOption(),
            answer.getIsCorrect(),
            q.getExplanation(),
            q.getSkillType()
        );
    }
}
