package com.studyplanner.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TimerSessionRequest {
    private Long dailyScheduleId;
    private Integer durationMinutes = 25;
}

