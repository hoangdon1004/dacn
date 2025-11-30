package com.project.toeicmvp.service.impl;

import com.project.toeicmvp.dto.*;
import com.project.toeicmvp.entity.Exam;
import com.project.toeicmvp.entity.ExamAnswer;
import com.project.toeicmvp.entity.Question;
import com.project.toeicmvp.entity.User;
import com.project.toeicmvp.repository.ExamAnswerRepository;
import com.project.toeicmvp.repository.ExamRepository;
import com.project.toeicmvp.repository.QuestionRepository;
import com.project.toeicmvp.service.ExamService;
import com.project.toeicmvp.util.SkillType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ExamServiceImpl implements ExamService {

    @Autowired
    private ExamRepository examRepository;

    @Autowired
    private QuestionRepository questionRepository;

    @Autowired
    private ExamAnswerRepository examAnswerRepository;

    // --- 1. BẮT ĐẦU BÀI THI MỚI ---
    @Override
    public ExamDTO startNewExam(User user) {
        Exam exam = new Exam();
        exam.setUser(user);
        exam.setCreatedAt(LocalDateTime.now());
        
        // Khởi tạo điểm số bằng 0
        exam.setTotalScore(0);
        exam.setReadingScore(0);
        exam.setVocabScore(0);
        exam.setGrammarScore(0);
        exam.setDurationSeconds(0);

        Exam savedExam = examRepository.save(exam);
        return convertToDTO(savedExam);
    }

    // --- 2. NỘP BÀI & TÍNH ĐIỂM (Logic quan trọng nhất) ---
    @Override
    @Transactional
    public ExamResultDTO submitExam(Long examId, Map<Long, String> answers, int durationSeconds, User user) {
        // 1. Tìm bài thi và kiểm tra quyền sở hữu
        Exam exam = examRepository.findById(examId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy bài thi với ID: " + examId));

        if (!exam.getUser().getUserId().equals(user.getUserId())) {
            throw new RuntimeException("Bạn không có quyền nộp bài thi này!");
        }

        // 2. Chuẩn bị biến để tính điểm
        int totalCorrect = 0;
        int vocabCorrect = 0;
        int grammarCorrect = 0;
        int readingCorrect = 0;

        List<ExamAnswer> examAnswersToSave = new ArrayList<>();

        // 3. Lấy thông tin các câu hỏi từ DB (để biết đáp án đúng)
        List<Question> questions = questionRepository.findAllById(answers.keySet());
        Map<Long, Question> questionMap = questions.stream()
                .collect(Collectors.toMap(Question::getQuestionId, q -> q));

        // 4. Duyệt qua từng câu trả lời của user
        for (Map.Entry<Long, String> entry : answers.entrySet()) {
            Long questionId = entry.getKey();
            String userSelectedOption = entry.getValue();
            
            Question question = questionMap.get(questionId);

            if (question != null) {
                // So sánh đáp án (Không phân biệt hoa thường)
                boolean isCorrect = userSelectedOption.equalsIgnoreCase(question.getCorrectOption());

                // Lưu vào danh sách chi tiết
                ExamAnswer examAnswer = new ExamAnswer();
                examAnswer.setExam(exam);
                examAnswer.setQuestion(question);
                examAnswer.setSelectedOption(userSelectedOption);
                examAnswer.setIsCorrect(isCorrect);
                // Lưu giải thích tại thời điểm thi (Snapshot)
                examAnswer.setExplanation(question.getExplanation()); 
                
                examAnswersToSave.add(examAnswer);

                // Cộng điểm nếu đúng
                if (isCorrect) {
                    totalCorrect++;
                    if (question.getSkillType() == SkillType.VOCABULARY) {
                        vocabCorrect++;
                    } else if (question.getSkillType() == SkillType.GRAMMAR) {
                        grammarCorrect++;
                    } else {
                        readingCorrect++;
                    }
                }
            }
        }

        // 5. Lưu toàn bộ chi tiết câu trả lời vào DB
        examAnswerRepository.saveAll(examAnswersToSave);

        // 6. Cập nhật điểm số vào bảng Exam
        // (Logic đơn giản: Mỗi câu 5 điểm. Tổng tối đa 100 câu * 5 = 500 điểm)
        int SCORE_PER_QUESTION = 5;
        
        exam.setTotalScore(totalCorrect * SCORE_PER_QUESTION);
        exam.setVocabScore(vocabCorrect * SCORE_PER_QUESTION);
        exam.setGrammarScore(grammarCorrect * SCORE_PER_QUESTION);
        exam.setReadingScore(readingCorrect * SCORE_PER_QUESTION);
        exam.setDurationSeconds(durationSeconds);

        examRepository.save(exam);

        // 7. Trả về kết quả chi tiết
        return getExamDetail(examId, user);
    }

    // --- 3. XEM CHI TIẾT KẾT QUẢ ---
    @Override
    public ExamResultDTO getExamDetail(Long examId, User user) {
        Exam exam = examRepository.findById(examId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy bài thi"));

        if (!exam.getUser().getUserId().equals(user.getUserId())) {
            throw new RuntimeException("Không có quyền xem kết quả bài thi này");
        }

        // Tạo DTO kết quả tổng quan
        ExamResultDTO result = new ExamResultDTO();
        result.setExamId(exam.getExamId());
        result.setTotalScore(exam.getTotalScore());
        result.setReadingScore(exam.getReadingScore());
        result.setVocabScore(exam.getVocabScore());
        result.setGrammarScore(exam.getGrammarScore());
        result.setDurationSeconds(exam.getDurationSeconds());
        result.setExamDate(exam.getCreatedAt());

        // Lấy danh sách chi tiết từng câu
        List<ExamAnswer> answers = examAnswerRepository.findByExam(exam);
        List<AnswerDetailDTO> details = new ArrayList<>();
        int correctCount = 0;

        // Map thống kê kỹ năng (Skill Analysis)
        Map<SkillType, int[]> skillStats = new HashMap<>(); // [0]: total, [1]: correct

        for (ExamAnswer ans : answers) {
            if (Boolean.TRUE.equals(ans.getIsCorrect())) {
                correctCount++;
            }

            // Tạo DTO chi tiết cho từng câu
            AnswerDetailDTO detail = new AnswerDetailDTO();
            detail.setQuestionId(ans.getQuestion().getQuestionId());
            detail.setQuestionContent(ans.getQuestion().getContent());
            
            // --- CẬP NHẬT TẠI ĐÂY: DÙNG SETTER ĐÚNG TÊN ---
            detail.setSelectedOption(ans.getSelectedOption());
            detail.setCorrectOption(ans.getQuestion().getCorrectOption());
            
            // Dùng setIsCorrect vì DTO khai báo là Boolean (Wrapper)
            detail.setIsCorrect(ans.getIsCorrect()); 
            
            detail.setExplanation(ans.getQuestion().getExplanation());
            detail.setSkillType(ans.getQuestion().getSkillType());
            
            details.add(detail);

            // Tính toán thống kê kỹ năng
            SkillType type = ans.getQuestion().getSkillType();
            skillStats.putIfAbsent(type, new int[]{0, 0});
            skillStats.get(type)[0]++; // Tổng số câu loại này
            if (Boolean.TRUE.equals(ans.getIsCorrect())) {
                skillStats.get(type)[1]++; // Số câu đúng loại này
            }
        }

        result.setCorrectCount(correctCount);
        result.setWrongCount(answers.size() - correctCount);
        result.setTotalQuestions(answers.size());
        result.setAnswerDetails(details);

        // Đóng gói phần phân tích kỹ năng
        ExamResultDTO.ExamAnalysis analysis = new ExamResultDTO.ExamAnalysis();
        List<ExamResultDTO.SkillAnalysis> skillAnalysisList = new ArrayList<>();

        for (Map.Entry<SkillType, int[]> entry : skillStats.entrySet()) {
            ExamResultDTO.SkillAnalysis sa = new ExamResultDTO.SkillAnalysis();
            sa.setSkillType(entry.getKey().name());
            sa.setTotal(entry.getValue()[0]);
            sa.setCorrect(entry.getValue()[1]);
            // Tính % chính xác
            double accuracy = (entry.getValue()[0] == 0) ? 0 : 
                              ((double) entry.getValue()[1] / entry.getValue()[0]) * 100;
            sa.setAccuracy(accuracy);
            skillAnalysisList.add(sa);
        }
        analysis.setSkillAnalysis(skillAnalysisList);
        result.setAnalysis(analysis);

        return result;
    }

    // --- 4. LỊCH SỬ THI ---
    @Override
    public List<ExamDTO> getExamHistory(User user) {
        return examRepository.findByUserOrderByCreatedAtDesc(user).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    // Helper: Convert Entity to DTO
    private ExamDTO convertToDTO(Exam exam) {
        ExamDTO dto = new ExamDTO();
        dto.setExamId(exam.getExamId());
        dto.setUserId(exam.getUser().getUserId());
        dto.setTotalScore(exam.getTotalScore());
        dto.setVocabScore(exam.getVocabScore());
        dto.setGrammarScore(exam.getGrammarScore());
        dto.setReadingScore(exam.getReadingScore());
        dto.setDurationSeconds(exam.getDurationSeconds());
        dto.setExamDate(exam.getCreatedAt());
        return dto;
    }
}