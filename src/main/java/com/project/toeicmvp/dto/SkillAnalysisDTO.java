package com.project.toeicmvp.dto;

import com.project.toeicmvp.util.SkillType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SkillAnalysisDTO {
    private SkillType skillType;
    private Integer correct;
    private Integer total;
    private Double accuracy; // % đúng
    private String status; // EXCELLENT, GOOD, NEED_IMPROVEMENT
}
