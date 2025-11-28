package com.project.toeicmvp.service;

import com.project.toeicmvp.entity.Question;
import com.project.toeicmvp.entity.User;
import com.project.toeicmvp.dto.QuestionCreateDTO;
import com.project.toeicmvp.dto.QuestionDTO;
import com.project.toeicmvp.repository.QuestionRepository;
import com.project.toeicmvp.util.SkillType;
import com.project.toeicmvp.util.ValidationUtils;
import com.project.toeicmvp.util.ValidationException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class QuestionService {
    @Autowired
    private QuestionRepository questionRepository;
    
    /**
     * Lấy tất cả câu hỏi chưa bị xóa
     */
    public List<QuestionDTO> getAllQuestions() {
        return questionRepository.findByIsDeletedFalse()
            .stream()
            .map(this::convertToDTO)
            .collect(Collectors.toList());
    }
    
    /**
     * Lấy câu hỏi theo kỹ năng
     */
    public List<QuestionDTO> getQuestionsBySkill(SkillType skillType) {
        return questionRepository.findBySkillTypeAndIsDeletedFalse(skillType)
            .stream()
            .map(this::convertToDTO)
            .collect(Collectors.toList());
    }
    
    /**
     * Tìm kiếm câu hỏi
     */
    public List<QuestionDTO> searchQuestions(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return getAllQuestions();
        }
        return questionRepository.searchByKeyword(keyword)
            .stream()
            .map(this::convertToDTO)
            .collect(Collectors.toList());
    }
    
    /**
     * Lấy 100 câu ngẫu nhiên cho bài thi thử
     */
    public List<QuestionDTO> getRandomQuestionsForExam(int count) {
        return questionRepository.findRandomQuestions(count)
            .stream()
            .map(this::convertToDTO)
            .collect(Collectors.toList());
    }
    
    /**
     * Lấy chi tiết một câu hỏi
     */
    public QuestionDTO getQuestionById(Long questionId) {
        Optional<Question> question = questionRepository.findById(questionId);
        if (!question.isPresent()) {
            throw new ValidationException("Câu hỏi không tồn tại");
        }
        return convertToDTO(question.get());
    }
    
    /**
     * Tạo câu hỏi mới
     */
    public QuestionDTO createQuestion(QuestionCreateDTO dto, User createdBy) {
        // Validation
        ValidationUtils.validateQuestionContent(dto.getContent());
        ValidationUtils.validateCorrectOption(dto.getCorrectOption());
        
        if (dto.getOptionA() == null || dto.getOptionA().trim().isEmpty()) {
            throw new ValidationException("Option A không được để trống");
        }
        if (dto.getOptionB() == null || dto.getOptionB().trim().isEmpty()) {
            throw new ValidationException("Option B không được để trống");
        }
        if (dto.getOptionC() == null || dto.getOptionC().trim().isEmpty()) {
            throw new ValidationException("Option C không được để trống");
        }
        if (dto.getOptionD() == null || dto.getOptionD().trim().isEmpty()) {
            throw new ValidationException("Option D không được để trống");
        }
        
        Question question = new Question();
        question.setContent(dto.getContent());
        question.setOptionA(dto.getOptionA());
        question.setOptionB(dto.getOptionB());
        question.setOptionC(dto.getOptionC());
        question.setOptionD(dto.getOptionD());
        question.setCorrectOption(dto.getCorrectOption());
        question.setSkillType(dto.getSkillType());
        question.setExplanation(dto.getExplanation());
        question.setCreatedBy(createdBy);
        question.setCreatedAt(LocalDateTime.now());
        question.setDeleted(false);
        
        Question saved = questionRepository.save(question);
        return convertToDTO(saved);
    }
    
    /**
     * Cập nhật câu hỏi
     */
    public QuestionDTO updateQuestion(Long questionId, QuestionCreateDTO dto, User user) {
        Question question = questionRepository.findById(questionId)
            .orElseThrow(() -> new ValidationException("Câu hỏi không tồn tại"));
        
        // Validation
        ValidationUtils.validateQuestionContent(dto.getContent());
        ValidationUtils.validateCorrectOption(dto.getCorrectOption());
        
        question.setContent(dto.getContent());
        question.setOptionA(dto.getOptionA());
        question.setOptionB(dto.getOptionB());
        question.setOptionC(dto.getOptionC());
        question.setOptionD(dto.getOptionD());
        question.setCorrectOption(dto.getCorrectOption());
        question.setSkillType(dto.getSkillType());
        question.setExplanation(dto.getExplanation());
        
        Question saved = questionRepository.save(question);
        return convertToDTO(saved);
    }
    
    /**
     * Xóa mềm câu hỏi
     */
    public void deleteQuestion(Long questionId) {
        Question question = questionRepository.findById(questionId)
            .orElseThrow(() -> new ValidationException("Câu hỏi không tồn tại"));
        
        question.setDeleted(true);
        questionRepository.save(question);
    }
    
    /**
     * Khôi phục câu hỏi
     */
    public void restoreQuestion(Long questionId) {
        Question question = questionRepository.findById(questionId)
            .orElseThrow(() -> new ValidationException("Câu hỏi không tồn tại"));
        
        question.setDeleted(false);
        questionRepository.save(question);
    }
    
    /**
     * Chuyển đổi Question sang QuestionDTO
     */
    private QuestionDTO convertToDTO(Question question) {
        return new QuestionDTO(
            question.getQuestionId(),
            question.getContent(),
            question.getOptionA(),
            question.getOptionB(),
            question.getOptionC(),
            question.getOptionD(),
            question.getCorrectOption(),
            question.getSkillType(),
            question.getExplanation()
        );
    }
}
