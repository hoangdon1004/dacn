package com.project.toeicmvp.dto;

import com.project.toeicmvp.util.SkillType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ScoreAnalysisDTO {
    private Double accuracy; // Tỷ lệ chính xác (%)
    private SkillType weakestSkill; // Kỹ năng yếu nhất
    private Double weakestSkillAccuracy; // % đúng kỹ năng yếu nhất
    private List<SkillAnalysisDTO> skillAnalysis; // Chi tiết từng kỹ năng
}
