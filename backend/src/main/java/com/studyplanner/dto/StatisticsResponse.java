package com.studyplanner.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class StatisticsResponse {
    private Double totalHoursStudied;
    private Double averageDailyHours;
    private Integer totalChaptersCompleted;
    private Integer totalSessions;
    private List<DailyStatistics> dailyStatistics;
    private List<WeeklyStatistics> weeklyStatistics;
    private List<MonthlyStatistics> monthlyStatistics;
    private Map<String, Double> subjectWiseHours;
    private String bestStudyDay;
    private Integer currentStreak;
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DailyStatistics {
        private String date;
        private Double hoursStudied;
        private Integer chaptersCompleted;
        private Integer sessionsCount;
    }
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class WeeklyStatistics {
        private String week;
        private Double totalHours;
        private Integer totalChapters;
        private Integer totalSessions;
    }
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class MonthlyStatistics {
        private String month;
        private Double totalHours;
        private Integer totalChapters;
        private Integer totalSessions;
    }
}

