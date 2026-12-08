package com.project.toeicmvp.service.impl;

import com.project.toeicmvp.dto.QuestionCreateDTO;
import com.project.toeicmvp.dto.QuestionDTO;
import com.project.toeicmvp.dto.QuestionImportDto;
import com.project.toeicmvp.entity.Question;
import com.project.toeicmvp.entity.User;
import com.project.toeicmvp.repository.QuestionRepository;
import com.project.toeicmvp.service.QuestionService;
import com.project.toeicmvp.util.QuestionStatus;
import com.project.toeicmvp.util.SkillType;
import com.project.toeicmvp.util.ValidationException;
import com.project.toeicmvp.util.ValidationUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class QuestionServiceImpl implements QuestionService {

    @Autowired
    private QuestionRepository questionRepository;

    // --- 1. TÍNH NĂNG UPLOAD FILE (BATCH CREATE) ---
    @Override
    @Transactional
    public List<QuestionDTO> createBatchQuestions(List<QuestionImportDto> dtos, User user) {
        return createBatchQuestions(dtos, user, QuestionStatus.APPROVED);
    }

    @Override
    @Transactional
    public List<QuestionDTO> createBatchQuestions(List<QuestionImportDto> dtos, User user, QuestionStatus status) {
        QuestionStatus targetStatus = (status != null) ? status : QuestionStatus.APPROVED;
        List<Question> questionsToSave = new ArrayList<>();
        int duplicateCount = 0;

        for (QuestionImportDto dto : dtos) {
            try {
                String text = dto.getText() != null ? dto.getText().trim() : "";
                String fullContent = text;
                
                if (dto.getPassage() != null && !dto.getPassage().trim().isEmpty()) {
                    fullContent = "Doan_van: " + dto.getPassage().trim() + "\n\n" + text;
                }

                // Check trùng lặp
                if (questionRepository.existsByContent(fullContent)) {
                    duplicateCount++;
                    System.out.println("Bỏ qua câu trùng: " + (text.length() > 20 ? text.substring(0, 20) : text) + "...");
                    continue;
                }

                Question q = new Question();
                q.setContent(fullContent);
                q.setOptionA(""); q.setOptionB(""); q.setOptionC(""); q.setOptionD("");

                if (dto.getOptions() != null) {
                    for (QuestionImportDto.OptionDto opt : dto.getOptions()) {
                        if (opt.getText() == null) continue;
                        String label = opt.getLabel().toUpperCase().replace(".", "").trim();
                        switch (label) {
                            case "A" -> q.setOptionA(opt.getText().trim());
                            case "B" -> q.setOptionB(opt.getText().trim());
                            case "C" -> q.setOptionC(opt.getText().trim());
                            case "D" -> q.setOptionD(opt.getText().trim());
                        }
                    }
                }

                q.setCorrectOption(
                    (dto.getCorrectAnswer() != null && !dto.getCorrectAnswer().isEmpty()) 
                    ? dto.getCorrectAnswer().toUpperCase() 
                    : "A" // Mặc định nếu không chỉ định
                );
                q.setExplanation(dto.getExplanation() != null ? dto.getExplanation() : "");
                
                // Set skill type từ DTO nếu có, nếu không mặc định là READING
                try {
                    if (dto.getSkillType() != null && !dto.getSkillType().isEmpty()) {
                        q.setSkillType(SkillType.valueOf(dto.getSkillType().toUpperCase()));
                    } else {
                        q.setSkillType(SkillType.READING);
                    }
                } catch (IllegalArgumentException e) {
                    q.setSkillType(SkillType.READING); // Nếu skillType không hợp lệ, mặc định READING
                }
                
                q.setCreatedBy(user);
                q.setStatus(targetStatus);
                q.setDeleted(false);
                q.setCreatedAt(LocalDateTime.now());

                questionsToSave.add(q);
                
            } catch (Exception e) {
                System.err.println("Lỗi xử lý câu " + dto.getNumber());
            }
        }

        if (!questionsToSave.isEmpty()) {
            List<Question> savedQuestions = questionRepository.saveAll(questionsToSave);
            return savedQuestions.stream().map(this::convertToDTO).collect(Collectors.toList());
        }
        
        return new ArrayList<>();
    }

    // --- 2. CÁC TÍNH NĂNG CRUD ---

    @Override
    public List<QuestionDTO> getAllQuestions() {
        return questionRepository.findByIsDeletedFalse().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<QuestionDTO> getQuestionsByUser(User user) {
        return questionRepository.findByCreatedByAndIsDeletedFalse(user).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<QuestionDTO> getQuestionsBySkill(SkillType skillType) {
        return questionRepository.findBySkillTypeAndIsDeletedFalse(skillType).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<QuestionDTO> searchQuestions(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return getAllQuestions();
        }
        return questionRepository.searchByKeyword(keyword).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<QuestionDTO> getRandomQuestionsForExam(int count) {
        return getRandomQuestionsForExam(count, null);
    }

    @Override
    public List<QuestionDTO> getRandomQuestionsForExam(int count, User user) {
        List<Question> list = (user != null)
                ? questionRepository.findRandomQuestionsForUser(user.getUserId(), count)
                : questionRepository.findRandomQuestions(count);
        return list.stream().map(this::convertToDTO).collect(Collectors.toList());
    }

    @Override
    @Transactional
    public QuestionDTO updateQuestionStatus(Long questionId, QuestionStatus status) {
        Question question = questionRepository.findById(questionId)
                .orElseThrow(() -> new ValidationException("Câu hỏi không tồn tại"));
        question.setStatus(status);
        return convertToDTO(questionRepository.save(question));
    }

    @Override
    public QuestionDTO getQuestionById(Long id) {
        Question question = questionRepository.findById(id)
                .orElseThrow(() -> new ValidationException("Câu hỏi không tồn tại"));
        return convertToDTO(question);
    }

    @Override
    public QuestionDTO createQuestion(QuestionCreateDTO dto, User createdBy) {
        ValidationUtils.validateQuestionContent(dto.getContent());
        ValidationUtils.validateCorrectOption(dto.getCorrectOption());
        
        if (isOptionEmpty(dto.getOptionA())) throw new ValidationException("Option A không được để trống");
        if (isOptionEmpty(dto.getOptionB())) throw new ValidationException("Option B không được để trống");
        if (isOptionEmpty(dto.getOptionC())) throw new ValidationException("Option C không được để trống");
        if (isOptionEmpty(dto.getOptionD())) throw new ValidationException("Option D không được để trống");

        Question question = new Question();
        mapDtoToEntity(dto, question);
        
        question.setCreatedBy(createdBy);
        question.setCreatedAt(LocalDateTime.now());
        question.setDeleted(false);

        return convertToDTO(questionRepository.save(question));
    }

    @Override
    public QuestionDTO updateQuestion(Long id, QuestionCreateDTO dto, User user) {
        Question question = questionRepository.findById(id)
                .orElseThrow(() -> new ValidationException("Câu hỏi không tồn tại"));

        ValidationUtils.validateQuestionContent(dto.getContent());
        ValidationUtils.validateCorrectOption(dto.getCorrectOption());

        mapDtoToEntity(dto, question);

        return convertToDTO(questionRepository.save(question));
    }

    @Override
    public void deleteQuestion(Long id) {
        Question question = questionRepository.findById(id)
                .orElseThrow(() -> new ValidationException("Câu hỏi không tồn tại"));
        // Hard delete - xóa hoàn toàn khỏi database
        questionRepository.delete(question);
    }

    @Override
    public void restoreQuestion(Long id) {
        Question question = questionRepository.findById(id)
                .orElseThrow(() -> new ValidationException("Câu hỏi không tồn tại"));
        question.setDeleted(false);
        questionRepository.save(question);
    }

    // --- 3. HELPER METHODS ---

    private void mapDtoToEntity(QuestionCreateDTO dto, Question q) {
        q.setContent(dto.getContent());
        q.setOptionA(dto.getOptionA());
        q.setOptionB(dto.getOptionB());
        q.setOptionC(dto.getOptionC());
        q.setOptionD(dto.getOptionD());
        q.setCorrectOption(dto.getCorrectOption());
        q.setSkillType(dto.getSkillType());
        q.setExplanation(dto.getExplanation());
    }

    private boolean isOptionEmpty(String opt) {
        return opt == null || opt.trim().isEmpty();
    }

    private QuestionDTO convertToDTO(Question q) {
        QuestionDTO dto = new QuestionDTO();
        dto.setQuestionId(q.getQuestionId());
        dto.setContent(q.getContent());
        dto.setOptionA(q.getOptionA());
        dto.setOptionB(q.getOptionB());
        dto.setOptionC(q.getOptionC());
        dto.setOptionD(q.getOptionD());
        dto.setCorrectOption(q.getCorrectOption());
        dto.setSkillType(q.getSkillType());
        dto.setStatus(q.getStatus() != null ? q.getStatus() : QuestionStatus.APPROVED);
        dto.setExplanation(q.getExplanation());
        dto.setCreatedAt(q.getCreatedAt());

        if (q.getCreatedBy() != null) {
            dto.setCreatedBy(q.getCreatedBy().getEmail());
        }
        
        return dto;
    }
}