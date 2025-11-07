package com.studyplanner.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TimerSessionResponse {
    private Long id;
    private Long dailyScheduleId;
    private LocalDateTime startTime;
    private LocalDateTime pausedAt;
    private Integer durationMinutes;
    private String status;
    private Long remainingSeconds;
    private String chapterName;
    private String subjectName;
}

