package com.project.toeicmvp.service.impl;

import com.project.toeicmvp.dto.ChartDataDTO;
import com.project.toeicmvp.dto.ExamDTO;
import com.project.toeicmvp.dto.UserProgressDTO;
import com.project.toeicmvp.entity.Exam;
import com.project.toeicmvp.entity.User;
import com.project.toeicmvp.repository.ExamRepository;
import com.project.toeicmvp.service.ProgressService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ProgressServiceImpl implements ProgressService {

    @Autowired
    private ExamRepository examRepository;

    @Override
    public UserProgressDTO getUserProgress(User user) {
        UserProgressDTO dto = new UserProgressDTO();

        // 1. Lấy danh sách tất cả bài thi (Mới nhất trước)
        List<Exam> exams = examRepository.findByUserOrderByCreatedAtDesc(user);
        dto.setTotalExams(exams.size());

        // 2. Tính điểm trung bình (Sử dụng hàm Repo đã viết, xử lý null an toàn)
        Double avgScore = examRepository.getAverageScoreByUser(user);
        dto.setAverageScore(avgScore != null ? Math.round(avgScore * 10.0) / 10.0 : 0.0); // Làm tròn 1 số thập phân

        // Điểm Vocab
        Double vocab = examRepository.getAverageVocabScoreByUser(user);
        dto.setVocabularyScore(vocab != null ? Math.round(vocab * 10.0) / 10.0 : 0.0);

        // Điểm Grammar
        Double grammar = examRepository.getAverageGrammarScoreByUser(user);
        dto.setGrammarScore(grammar != null ? Math.round(grammar * 10.0) / 10.0 : 0.0);
        
        // (Đã xóa dòng dto.se(...) bị lỗi vì DTO hiện tại không có trường averageReadingScore)

        // 3. Map danh sách Exam sang ExamDTO (Lấy tối đa 5 bài gần nhất)
        List<ExamDTO> recentExams = exams.stream()
                .limit(5)
                .map(this::convertToDTO)
                .collect(Collectors.toList());
        
        dto.setRecentExams(recentExams);

        return dto;
    }

    @Override
    public List<ChartDataDTO> getMonthlyProgress(User user, YearMonth month) {
        // Xác định ngày đầu và ngày cuối tháng
        LocalDateTime start = month.atDay(1).atStartOfDay();
        LocalDateTime end = month.atEndOfMonth().atTime(23, 59, 59);

        // Lấy danh sách thi trong tháng
        List<Exam> exams = examRepository.findByUserAndDateRange(user, start, end);

        // Convert sang ChartDataDTO (Label: Ngày, Value: Điểm)
        List<ChartDataDTO> chartData = new ArrayList<>();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM");

        for (Exam exam : exams) {
            String dateLabel = exam.getCreatedAt().format(formatter);
            Double score = (double) exam.getTotalScore();
            chartData.add(new ChartDataDTO(dateLabel, score));
        }

        return chartData;
    }

    // Helper chuyển đổi DTO
    private ExamDTO convertToDTO(Exam exam) {
        return new ExamDTO(
            exam.getExamId(),
            exam.getUser().getUserId(),
            exam.getTotalScore(),
            exam.getVocabScore(),
            exam.getGrammarScore(),
            exam.getReadingScore(),
            exam.getDurationSeconds(),
            exam.getCreatedAt()
        );
    }
}