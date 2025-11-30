package com.project.toeicmvp.service;

import com.project.toeicmvp.dto.ExamDTO;
import com.project.toeicmvp.dto.ExamResultDTO;
import com.project.toeicmvp.entity.User;
import java.util.List;
import java.util.Map;

public interface ExamService {
    
    ExamDTO startNewExam(User user);

    ExamResultDTO submitExam(Long examId, Map<Long, String> answers, int durationSeconds, User user);

    List<ExamDTO> getExamHistory(User user);

    ExamResultDTO getExamDetail(Long examId, User user);
}