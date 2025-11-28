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
        
        // Lấy tất cả bài thi
        List<ExamDTO> exams = examRepository.findByUserOrderByCreatedAtDesc(user)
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
        
        progress.setTotalExams(exams.size());
        
        // Điểm trung bình
        Double avgScore = examRepository.getAverageScoreByUser(user);
        Double avgVocab = examRepository.getAverageVocabScoreByUser(user);
        Double avgGrammar = examRepository.getAverageGrammarScoreByUser(user);
        Double avgReading = examRepository.getAverageReadingScoreByUser(user);
        
        progress.setAverageScore(avgScore != null ? avgScore : 0.0);
        progress.setAverageVocabScore(avgVocab != null ? avgVocab : 0.0);
        progress.setAverageGrammarScore(avgGrammar != null ? avgGrammar : 0.0);
        progress.setAverageReadingScore(avgReading != null ? avgReading : 0.0);
        
        // Bài thi gần nhất
        if (!exams.isEmpty()) {
            progress.setLastExamDate(exams.get(0).getCreatedAt());
            progress.setRecentExams(exams.stream().limit(5).collect(Collectors.toList()));
        }
        
        // Dữ liệu biểu đồ
        List<ChartDataDTO> chartData = exams.stream()
            .map(e -> new ChartDataDTO(
                e.getCreatedAt(),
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
