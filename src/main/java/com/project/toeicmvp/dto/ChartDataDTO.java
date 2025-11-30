package com.project.toeicmvp.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ChartDataDTO {
    // Chỉ giữ lại 2 trường này để khớp với hàm khởi tạo 2 tham số
    private String label; // Ví dụ: "01/11", "02/11" (Trục hoành)
    private Double value; // Ví dụ: 450.0 (Trục tung)
}