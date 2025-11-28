package com.project.toeicmvp.service;

import com.project.toeicmvp.entity.Exam;
import com.project.toeicmvp.entity.ExamAnswer;
import com.project.toeicmvp.entity.Question;
import com.project.toeicmvp.entity.User;
import com.project.toeicmvp.dto.ExamDTO;
import com.project.toeicmvp.dto.ExamResultDTO;
import com.project.toeicmvp.dto.AnswerDetailDTO;
import com.project.toeicmvp.repository.ExamRepository;
import com.project.toeicmvp.repository.ExamAnswerRepository;
import com.project.toeicmvp.repository.QuestionRepository;
import com.project.toeicmvp.util.ScoreCalculator;
import com.project.toeicmvp.util.ValidationException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ExamService {
    @Autowired
    private ExamRepository examRepository;
    
    @Autowired
    private ExamAnswerRepository examAnswerRepository;
    
    @Autowired
    private QuestionRepository questionRepository;
    
    @Autowired
    private ScoreCalculator scoreCalculator;
    
    /**
     * Tạo bài thi mới
     */
    @Transactional
    public ExamDTO startNewExam(User user) {
        Exam exam = new Exam();
        exam.setUser(user);
        exam.setCreatedAt(LocalDateTime.now());
        
        Exam saved = examRepository.save(exam);
        
        return new ExamDTO(
            saved.getExamId(),
            null,
            null,
            null,
            null,
            null,
            saved.getCreatedAt()
        );
    }
    
    /**
     * Nộp bài thi và chấm điểm
     */
    @Transactional
    public ExamResultDTO submitExam(Long examId, Map<Long, String> answers, int durationSeconds, User user) {
        Exam exam = examRepository.findByExamIdAndUser(examId, user)
            .orElseThrow(() -> new ValidationException("Bài thi không tồn tại hoặc không thuộc về bạn"));
        
        List<ExamAnswer> examAnswers = new java.util.ArrayList<>();
        
        // Tạo ExamAnswer cho từng câu
        for (Map.Entry<Long, String> entry : answers.entrySet()) {
            Long questionId = entry.getKey();
            String selectedOption = entry.getValue();
            
            Question question = questionRepository.findById(questionId)
                .orElseThrow(() -> new ValidationException("Câu hỏi ID " + questionId + " không tồn tại"));
            
            ExamAnswer examAnswer = new ExamAnswer();
            examAnswer.setExam(exam);
            examAnswer.setQuestion(question);
            examAnswer.setSelectedOption(selectedOption);
            examAnswer.setIsCorrect(question.getCorrectOption().equals(selectedOption));
            
            examAnswers.add(examAnswerRepository.save(examAnswer));
        }
        
        // Tính điểm
        Map<String, Integer> scores = scoreCalculator.calculateScores(examAnswers);
        exam.setTotalScore(scores.get("totalScore"));
        exam.setVocabScore(scores.get("vocabScore"));
        exam.setGrammarScore(scores.get("grammarScore"));
        exam.setReadingScore(scores.get("readingScore"));
        exam.setDurationSeconds(durationSeconds);
        
        Exam saved = examRepository.save(exam);
        
        // Tạo result DTO
        ExamResultDTO result = new ExamResultDTO();
        result.setExamId(saved.getExamId());
        result.setTotalScore(saved.getTotalScore());
        result.setVocabScore(saved.getVocabScore());
        result.setGrammarScore(saved.getGrammarScore());
        result.setReadingScore(saved.getReadingScore());
        result.setDurationSeconds(saved.getDurationSeconds());
        result.setAnswerDetails(
            examAnswers.stream()
                .map(scoreCalculator::convertToAnswerDetail)
                .collect(Collectors.toList())
        );
        result.setAnalysis(scoreCalculator.analyzeAnswers(examAnswers));
        
        return result;
    }
    
    /**
     * Lấy lịch sử bài thi
     */
    public List<ExamDTO> getExamHistory(User user) {
        return examRepository.findByUserOrderByCreatedAtDesc(user)
            .stream()
            .map(e -> new ExamDTO(
                e.getExamId(),
                e.getTotalScore(),
                e.getVocabScore(),
                e.getGrammarScore(),
                e.getReadingScore(),
                e.getDurationSeconds(),
                e.getCreatedAt()
            ))
            .collect(Collectors.toList());
    }
    
    /**
     * Lấy chi tiết một bài thi
     */
    public ExamResultDTO getExamDetail(Long examId, User user) {
        Exam exam = examRepository.findByExamIdAndUser(examId, user)
            .orElseThrow(() -> new ValidationException("Bài thi không tồn tại"));
        
        List<ExamAnswer> answers = examAnswerRepository.findByExam(exam);
        
        ExamResultDTO result = new ExamResultDTO();
        result.setExamId(exam.getExamId());
        result.setTotalScore(exam.getTotalScore());
        result.setVocabScore(exam.getVocabScore());
        result.setGrammarScore(exam.getGrammarScore());
        result.setReadingScore(exam.getReadingScore());
        result.setDurationSeconds(exam.getDurationSeconds());
        result.setAnswerDetails(
            answers.stream()
                .map(scoreCalculator::convertToAnswerDetail)
                .collect(Collectors.toList())
        );
        result.setAnalysis(scoreCalculator.analyzeAnswers(answers));
        
        return result;
    }
}
