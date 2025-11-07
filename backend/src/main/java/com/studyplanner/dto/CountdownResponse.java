package com.studyplanner.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CountdownResponse {
    private Long daysRemaining;
    private Long hoursRemaining;
    private Double progressPercentage;
    private Double requiredDailyHours;
    private Boolean isBehindSchedule;
    private String motivationalMessage;
}

