package com.studyplanner.dto.ai;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class StudyPlanResponseDTO {
    private List<DailyPlanDTO> dailyPlan;

    public List<DailyPlanDTO> getDailyPlan() { return dailyPlan; }
    public void setDailyPlan(List<DailyPlanDTO> dailyPlan) { this.dailyPlan = dailyPlan; }
}
