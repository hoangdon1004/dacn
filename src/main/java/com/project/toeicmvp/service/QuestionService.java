package com.project.toeicmvp.service;

import com.project.toeicmvp.dto.QuestionCreateDTO;
import com.project.toeicmvp.dto.QuestionDTO;
import com.project.toeicmvp.dto.QuestionImportDto;
import com.project.toeicmvp.entity.User;
import com.project.toeicmvp.util.QuestionStatus;
import com.project.toeicmvp.util.SkillType;

import java.util.List;

public interface QuestionService {
    
    List<QuestionDTO> getAllQuestions();
    List<QuestionDTO> getQuestionsBySkill(SkillType skillType);
    List<QuestionDTO> searchQuestions(String keyword);
    List<QuestionDTO> getRandomQuestionsForExam(int count);
    List<QuestionDTO> getRandomQuestionsForExam(int count, User user);
    QuestionDTO getQuestionById(Long questionId);
    QuestionDTO createQuestion(QuestionCreateDTO dto, User createdBy);
    QuestionDTO updateQuestion(Long questionId, QuestionCreateDTO dto, User user);
    void deleteQuestion(Long questionId);
    void restoreQuestion(Long questionId);
    
    // Hàm upload file
    List<QuestionDTO> createBatchQuestions(List<QuestionImportDto> dtos, User user);
    List<QuestionDTO> createBatchQuestions(List<QuestionImportDto> dtos, User user, QuestionStatus status);
    QuestionDTO updateQuestionStatus(Long questionId, QuestionStatus status);

    // Hàm lấy theo user (phân quyền)
    List<QuestionDTO> getQuestionsByUser(User user);
}