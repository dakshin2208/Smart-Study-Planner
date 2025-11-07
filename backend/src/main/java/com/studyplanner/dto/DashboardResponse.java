package com.studyplanner.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DashboardResponse {
    private LocalDate date;
    private List<DailyScheduleResponse> todaySchedules;
    private ProgressStatsResponse progressStats;
    private ReminderResponse reminder;
    private CountdownResponse countdown;
}

