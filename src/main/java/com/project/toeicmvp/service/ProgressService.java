package com.project.toeicmvp.service;

import com.project.toeicmvp.dto.ChartDataDTO;
import com.project.toeicmvp.dto.UserProgressDTO;
import com.project.toeicmvp.entity.User;
import java.time.YearMonth;
import java.util.List;

public interface ProgressService {
    // Lấy thống kê tổng quan
    UserProgressDTO getUserProgress(User user);

    // Lấy dữ liệu biểu đồ theo tháng
    List<ChartDataDTO> getMonthlyProgress(User user, YearMonth month);
}