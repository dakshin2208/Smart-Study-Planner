package com.studyplanner.service;

import com.studyplanner.dto.StatisticsResponse;
import com.studyplanner.model.StudyPlan;
import com.studyplanner.model.StudyStatistics;
import com.studyplanner.model.StudyStreak;
import com.studyplanner.repository.StudyPlanRepository;
import com.studyplanner.repository.StudyStatisticsRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class StatisticsService {
    
    private final StudyStatisticsRepository statisticsRepository;
    private final StudyPlanRepository studyPlanRepository;
    private final StreakService streakService;
    
    public StatisticsResponse getStatistics(Long planId) {
        StudyPlan studyPlan = studyPlanRepository.findById(planId)
                .orElseThrow(() -> new RuntimeException("Study plan not found"));
        
        List<StudyStatistics> allStats = statisticsRepository.findByStudyPlanId(planId);
        
        StatisticsResponse response = new StatisticsResponse();
        
        // Total hours studied
        Double totalHours = statisticsRepository.getTotalHoursByPlanId(planId);
        response.setTotalHoursStudied(totalHours != null ? totalHours : 0.0);
        
        // Average daily hours (last 30 days)
        LocalDate thirtyDaysAgo = LocalDate.now().minusDays(30);
        Double avgHours = statisticsRepository.getAverageHoursByPlanId(planId, thirtyDaysAgo);
        response.setAverageDailyHours(avgHours != null ? avgHours : 0.0);
        
        // Total chapters completed
        Integer totalChapters = statisticsRepository.getTotalChaptersCompletedByPlanId(planId);
        response.setTotalChaptersCompleted(totalChapters != null ? totalChapters : 0);
        
        // Total sessions
        Integer totalSessions = statisticsRepository.getTotalSessionsByPlanId(planId);
        response.setTotalSessions(totalSessions != null ? totalSessions : 0);
        
        // Daily statistics (last 30 days)
        LocalDate startDate = LocalDate.now().minusDays(30);
        List<StudyStatistics> recentStats = statisticsRepository
                .findByUserIdAndPlanIdAndDateRange(
                    studyPlan.getUser().getId(),
                    planId,
                    startDate,
                    LocalDate.now()
                );
        
        response.setDailyStatistics(mapToDailyStatistics(recentStats));
        
        // Weekly statistics (last 12 weeks)
        response.setWeeklyStatistics(calculateWeeklyStatistics(allStats));
        
        // Monthly statistics
        response.setMonthlyStatistics(calculateMonthlyStatistics(allStats));
        
        // Subject-wise hours (simplified - would need to join with subjects)
        response.setSubjectWiseHours(new HashMap<>());
        
        // Best study day
        response.setBestStudyDay(findBestStudyDay(recentStats));
        
        // Current streak
        try {
            // Use a query to get user ID to avoid lazy loading issues
            Long userId = studyPlan.getUser().getId();
            StudyStreak streak = streakService.getStreak(userId, planId);
            response.setCurrentStreak(streak != null ? streak.getCurrentStreak() : 0);
        } catch (Exception e) {
            response.setCurrentStreak(0);
        }
        
        return response;
    }
    
    private List<StatisticsResponse.DailyStatistics> mapToDailyStatistics(List<StudyStatistics> stats) {
        return stats.stream()
                .map(s -> {
                    StatisticsResponse.DailyStatistics daily = new StatisticsResponse.DailyStatistics();
                    daily.setDate(s.getDate().format(DateTimeFormatter.ISO_DATE));
                    daily.setHoursStudied(s.getHoursStudied());
                    daily.setChaptersCompleted(s.getChaptersCompleted());
                    daily.setSessionsCount(s.getSessionsCount());
                    return daily;
                })
                .sorted(Comparator.comparing(StatisticsResponse.DailyStatistics::getDate))
                .collect(Collectors.toList());
    }
    
    private List<StatisticsResponse.WeeklyStatistics> calculateWeeklyStatistics(List<StudyStatistics> stats) {
        Map<String, StatisticsResponse.WeeklyStatistics> weeklyMap = new HashMap<>();
        
        for (StudyStatistics stat : stats) {
            String week = getWeekKey(stat.getDate());
            weeklyMap.computeIfAbsent(week, k -> {
                StatisticsResponse.WeeklyStatistics weekly = new StatisticsResponse.WeeklyStatistics();
                weekly.setWeek(week);
                weekly.setTotalHours(0.0);
                weekly.setTotalChapters(0);
                weekly.setTotalSessions(0);
                return weekly;
            });
            
            StatisticsResponse.WeeklyStatistics weekly = weeklyMap.get(week);
            weekly.setTotalHours(weekly.getTotalHours() + stat.getHoursStudied());
            weekly.setTotalChapters(weekly.getTotalChapters() + stat.getChaptersCompleted());
            weekly.setTotalSessions(weekly.getTotalSessions() + stat.getSessionsCount());
        }
        
        return weeklyMap.values().stream()
                .sorted(Comparator.comparing(StatisticsResponse.WeeklyStatistics::getWeek))
                .collect(Collectors.toList());
    }
    
    private List<StatisticsResponse.MonthlyStatistics> calculateMonthlyStatistics(List<StudyStatistics> stats) {
        Map<String, StatisticsResponse.MonthlyStatistics> monthlyMap = new HashMap<>();
        
        for (StudyStatistics stat : stats) {
            String month = stat.getDate().format(DateTimeFormatter.ofPattern("yyyy-MM"));
            monthlyMap.computeIfAbsent(month, k -> {
                StatisticsResponse.MonthlyStatistics monthly = new StatisticsResponse.MonthlyStatistics();
                monthly.setMonth(month);
                monthly.setTotalHours(0.0);
                monthly.setTotalChapters(0);
                monthly.setTotalSessions(0);
                return monthly;
            });
            
            StatisticsResponse.MonthlyStatistics monthly = monthlyMap.get(month);
            monthly.setTotalHours(monthly.getTotalHours() + stat.getHoursStudied());
            monthly.setTotalChapters(monthly.getTotalChapters() + stat.getChaptersCompleted());
            monthly.setTotalSessions(monthly.getTotalSessions() + stat.getSessionsCount());
        }
        
        return monthlyMap.values().stream()
                .sorted(Comparator.comparing(StatisticsResponse.MonthlyStatistics::getMonth))
                .collect(Collectors.toList());
    }
    
    private String getWeekKey(LocalDate date) {
        int year = date.getYear();
        int week = date.get(java.time.temporal.WeekFields.ISO.weekOfWeekBasedYear());
        return String.format("%d-W%02d", year, week);
    }
    
    private String findBestStudyDay(List<StudyStatistics> stats) {
        if (stats.isEmpty()) {
            return "No data";
        }
        
        return stats.stream()
                .max(Comparator.comparing(StudyStatistics::getHoursStudied))
                .map(s -> s.getDate().format(DateTimeFormatter.ofPattern("EEEE, MMMM d")))
                .orElse("No data");
    }
}

