package com.project.toeicmvp.service;

import com.project.toeicmvp.entity.User;
import com.project.toeicmvp.dto.ProgressDTO;
import com.project.toeicmvp.dto.ExamDTO;
import com.project.toeicmvp.dto.ChartDataDTO;
import com.project.toeicmvp.repository.ExamRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ProgressService {

    @Autowired
    private ExamRepository examRepository;

    /**
     * Lấy thông tin tiến bộ của user
     */
    public ProgressDTO getProgress(User user) {
        ProgressDTO progress = new ProgressDTO();

        // 1. Lấy danh sách bài thi và chuyển sang DTO
        List<ExamDTO> exams = examRepository.findByUserOrderByCreatedAtDesc(user)
            .stream()
            .map(e -> new ExamDTO(
                e.getExamId(),
                e.getUser().getUserId(), // <--- ĐÃ THÊM: userId (để khớp Constructor)
                e.getTotalScore(),
                e.getVocabScore(),
                e.getGrammarScore(),
                e.getReadingScore(),
                e.getDurationSeconds(),
                e.getCreatedAt() // Entity dùng getCreatedAt, map sang DTO là examDate
            ))
            .collect(Collectors.toList());

        progress.setTotalExams(exams.size());

        // 2. Tính điểm trung bình (Gọi Repository)
        // Lưu ý: Cần đảm bảo ExamRepository đã có các hàm @Query này (xem bên dưới)
        Double avgScore = examRepository.getAverageScoreByUser(user);
        Double avgVocab = examRepository.getAverageVocabScoreByUser(user);
        Double avgGrammar = examRepository.getAverageGrammarScoreByUser(user);
        Double avgReading = examRepository.getAverageReadingScoreByUser(user);

        progress.setAverageScore(avgScore != null ? avgScore : 0.0);
        progress.setAverageVocabScore(avgVocab != null ? avgVocab : 0.0);
        progress.setAverageGrammarScore(avgGrammar != null ? avgGrammar : 0.0);
        progress.setAverageReadingScore(avgReading != null ? avgReading : 0.0);

        // 3. Lấy bài thi gần nhất
        if (!exams.isEmpty()) {
            // SỬA LỖI: DTO dùng getExamDate(), không phải getCreatedAt()
            progress.setLastExamDate(exams.get(0).getExamDate()); 
            progress.setRecentExams(exams.stream().limit(5).collect(Collectors.toList()));
        }

        // 4. Dữ liệu biểu đồ
        List<ChartDataDTO> chartData = exams.stream()
            .map(e -> new ChartDataDTO(
                e.getExamDate(), // Sửa thành getExamDate()
                e.getTotalScore(),
                e.getVocabScore(),
                e.getGrammarScore(),
                e.getReadingScore()
            ))
            .collect(Collectors.toList());

        progress.setScoreHistory(chartData);

        return progress;
    }

    /**
     * Lấy biểu đồ tiến bộ trong tháng
     */
    public List<ChartDataDTO> getMonthlyProgress(User user, YearMonth month) {
        LocalDateTime startDate = month.atDay(1).atStartOfDay();
        LocalDateTime endDate = month.atEndOfMonth().atTime(23, 59, 59);

        // Lưu ý: Cần đảm bảo ExamRepository đã có hàm findByUserAndDateRange
        return examRepository.findByUserAndDateRange(user, startDate, endDate)
            .stream()
            .map(e -> new ChartDataDTO(
                e.getCreatedAt(),
                e.getTotalScore(),
                e.getVocabScore(),
                e.getGrammarScore(),
                e.getReadingScore()
            ))
            .collect(Collectors.toList());
    }
}