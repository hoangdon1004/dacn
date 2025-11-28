package com.project.toeicmvp.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ChartDataDTO {
    private LocalDateTime date;
    private Integer score;
    private Integer vocabScore;
    private Integer grammarScore;
    private Integer readingScore;
}
