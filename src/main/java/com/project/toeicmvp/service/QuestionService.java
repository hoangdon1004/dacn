package com.project.toeicmvp.service;

import com.project.toeicmvp.dto.QuestionCreateDTO;
import com.project.toeicmvp.dto.QuestionDTO;
import com.project.toeicmvp.dto.QuestionImportDto;
import com.project.toeicmvp.entity.User;
import com.project.toeicmvp.util.SkillType;

import java.util.List;

public interface QuestionService {
    
    /**
     * Lấy tất cả câu hỏi chưa bị xóa
     */
    List<QuestionDTO> getAllQuestions();

    /**
     * Lấy câu hỏi theo kỹ năng
     */
    List<QuestionDTO> getQuestionsBySkill(SkillType skillType);

    /**
     * Tìm kiếm câu hỏi
     */
    List<QuestionDTO> searchQuestions(String keyword);

    /**
     * Lấy danh sách câu hỏi ngẫu nhiên (cho đề thi)
     */
    List<QuestionDTO> getRandomQuestionsForExam(int count);

    /**
     * Lấy chi tiết một câu hỏi
     */
    QuestionDTO getQuestionById(Long questionId);

    /**
     * Tạo câu hỏi mới (Đơn lẻ)
     */
    QuestionDTO createQuestion(QuestionCreateDTO dto, User createdBy);

    /**
     * Cập nhật câu hỏi
     */
    QuestionDTO updateQuestion(Long questionId, QuestionCreateDTO dto, User user);

    /**
     * Xóa mềm câu hỏi
     */
    void deleteQuestion(Long questionId);

    /**
     * Khôi phục câu hỏi
     */
    void restoreQuestion(Long questionId);

    /**
     * Tạo hàng loạt câu hỏi từ file upload
     */
    List<QuestionDTO> createBatchQuestions(List<QuestionImportDto> dtos, User user);


    // Thêm dòng này vào interface QuestionService
List<QuestionDTO> getQuestionsByUser(User user);
}