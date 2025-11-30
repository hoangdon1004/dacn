package com.project.toeicmvp.service.impl;

import com.project.toeicmvp.dto.QuestionCreateDTO;
import com.project.toeicmvp.dto.QuestionDTO;
import com.project.toeicmvp.dto.QuestionImportDto;
import com.project.toeicmvp.entity.Question;
import com.project.toeicmvp.entity.User;
import com.project.toeicmvp.repository.QuestionRepository;
import com.project.toeicmvp.service.QuestionService;
import com.project.toeicmvp.util.SkillType;
import com.project.toeicmvp.util.ValidationException; // Đảm bảo bạn đã có class này
import com.project.toeicmvp.util.ValidationUtils;     // Đảm bảo bạn đã có class này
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

    // --- 1. TÍNH NĂNG UPLOAD FILE (BATCH CREATE) - PHIÊN BẢN AN TOÀN ---
// --- CẬP NHẬT HÀM NÀY ---
    @Override
    @Transactional
    public List<QuestionDTO> createBatchQuestions(List<QuestionImportDto> dtos, User user) {
        List<Question> questionsToSave = new ArrayList<>();
        int duplicateCount = 0; // Biến đếm số câu trùng

        for (QuestionImportDto dto : dtos) {
            try {
                // 1. Xử lý Content (Ghép đoạn văn nếu có)
                String text = dto.getText() != null ? dto.getText().trim() : "";
                String fullContent = text;
                
                if (dto.getPassage() != null && !dto.getPassage().trim().isEmpty()) {
                    fullContent = "Doan_van: " + dto.getPassage().trim() + "\n\n" + text;
                }

                // --- KIỂM TRA TRÙNG LẶP TẠI ĐÂY ---
                if (questionRepository.existsByContent(fullContent)) {
                    duplicateCount++;
                    System.out.println("Bỏ qua câu trùng: " + text.substring(0, Math.min(text.length(), 30)) + "...");
                    continue; // Bỏ qua vòng lặp này, không lưu
                }
                // -----------------------------------

                Question q = new Question();
                q.setContent(fullContent);

                // 2. Khởi tạo options mặc định
                q.setOptionA(""); q.setOptionB(""); q.setOptionC(""); q.setOptionD("");

                // 3. Map đáp án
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

                // 4. Các giá trị khác
                q.setCorrectOption("A");
                q.setSkillType(SkillType.READING);
                q.setCreatedBy(user);
                q.setDeleted(false);
                q.setCreatedAt(LocalDateTime.now());

                questionsToSave.add(q);
                
            } catch (Exception e) {
                System.err.println("Lỗi xử lý câu " + dto.getNumber());
            }
        }

        // Lưu các câu KHÔNG TRÙNG vào DB
        if (!questionsToSave.isEmpty()) {
            List<Question> savedQuestions = questionRepository.saveAll(questionsToSave);
            
            // (Tùy chọn) Bạn có thể log ra console để biết
            System.out.println("Đã lưu: " + savedQuestions.size() + " câu. Bỏ qua trùng: " + duplicateCount + " câu.");
            
            return savedQuestions.stream().map(this::convertToDTO).collect(Collectors.toList());
        }
        
        return new ArrayList<>();
    }
    // --- 2. CÁC TÍNH NĂNG CRUD (LOGIC CỦA BẠN CHUYỂN SANG) ---

    @Override
    public List<QuestionDTO> getAllQuestions() {
        return questionRepository.findByIsDeletedFalse().stream()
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
        return questionRepository.findRandomQuestions(count).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public QuestionDTO getQuestionById(Long id) {
        Question question = questionRepository.findById(id)
                .orElseThrow(() -> new ValidationException("Câu hỏi không tồn tại"));
        return convertToDTO(question);
    }

    @Override
    public QuestionDTO createQuestion(QuestionCreateDTO dto, User createdBy) {
        // Validation Logic (Giữ nguyên của bạn)
        ValidationUtils.validateQuestionContent(dto.getContent());
        ValidationUtils.validateCorrectOption(dto.getCorrectOption());

        if (isOptionEmpty(dto.getOptionA())) throw new ValidationException("Option A không được để trống");
        if (isOptionEmpty(dto.getOptionB())) throw new ValidationException("Option B không được để trống");
        if (isOptionEmpty(dto.getOptionC())) throw new ValidationException("Option C không được để trống");
        if (isOptionEmpty(dto.getOptionD())) throw new ValidationException("Option D không được để trống");

        Question question = new Question();
        mapDtoToEntity(dto, question); // Gọi hàm phụ để map dữ liệu cho gọn
        
        question.setCreatedBy(createdBy);
        question.setCreatedAt(LocalDateTime.now());
        question.setDeleted(false);

        return convertToDTO(questionRepository.save(question));
    }

    @Override
    public QuestionDTO updateQuestion(Long id, QuestionCreateDTO dto, User user) {
        Question question = questionRepository.findById(id)
                .orElseThrow(() -> new ValidationException("Câu hỏi không tồn tại"));

        // Validation Logic
        ValidationUtils.validateQuestionContent(dto.getContent());
        ValidationUtils.validateCorrectOption(dto.getCorrectOption());

        mapDtoToEntity(dto, question); // Cập nhật thông tin mới

        return convertToDTO(questionRepository.save(question));
    }


    // Trong file QuestionServiceImpl.java

    @Override
    public List<QuestionDTO> getQuestionsByUser(User user) {
        return questionRepository.findByCreatedByAndIsDeletedFalse(user)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public void deleteQuestion(Long id) {
        Question question = questionRepository.findById(id)
                .orElseThrow(() -> new ValidationException("Câu hỏi không tồn tại"));
        question.setDeleted(true); // Soft Delete
        questionRepository.save(question);
    }

    @Override
    public void restoreQuestion(Long id) {
        Question question = questionRepository.findById(id)
                .orElseThrow(() -> new ValidationException("Câu hỏi không tồn tại"));
        question.setDeleted(false);
        questionRepository.save(question);
    }

    // --- 3. CÁC HÀM TIỆN ÍCH (HELPER METHODS) ---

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
    dto.setExplanation(q.getExplanation());
    
    // Sửa lỗi tại đây:
    dto.setCreatedAt(q.getCreatedAt()); // Gán ngày giờ đúng kiểu LocalDateTime

    if (q.getCreatedBy() != null) {
        dto.setCreatedBy(q.getCreatedBy().getEmail()); // Gán email người tạo đúng vào field createdBy
    }
    
    return dto;
}
}