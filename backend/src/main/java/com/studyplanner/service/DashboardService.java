package com.studyplanner.service;

import com.studyplanner.dto.*;
import com.studyplanner.model.DailySchedule;
import com.studyplanner.repository.DailyScheduleRepository;
import com.studyplanner.repository.StudyPlanRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DashboardService {
    
    private final DailyScheduleRepository dailyScheduleRepository;
    private final ProgressCalculationService progressCalculationService;
    private final ReminderService reminderService;
    private final StudyPlanRepository studyPlanRepository;
    
    public DashboardResponse getDashboard(Long studyPlanId, LocalDate date) {
        if (date == null) {
            date = LocalDate.now();
        }
        
        // Get today's schedules
        List<DailySchedule> schedules = dailyScheduleRepository
                .findByStudyPlanIdAndDateWithDetails(studyPlanId, date);
        
        List<DailyScheduleResponse> scheduleResponses = schedules.stream()
                .map(this::mapScheduleToResponse)
                .collect(Collectors.toList());
        
        // Get progress stats
        ProgressStatsResponse progressStats = progressCalculationService.calculateProgress(studyPlanId);
        
        // Get reminder
        ReminderResponse reminder = reminderService.getReminder(studyPlanId, date);
        
        // Calculate countdown
        CountdownResponse countdown = calculateCountdown(studyPlanId, progressStats);
        
        DashboardResponse response = new DashboardResponse();
        response.setDate(date);
        response.setTodaySchedules(scheduleResponses);
        response.setProgressStats(progressStats);
        response.setReminder(reminder);
        response.setCountdown(countdown);
        
        return response;
    }
    
    public CountdownResponse getCountdown(Long studyPlanId, ProgressStatsResponse progressStats) {
        return calculateCountdown(studyPlanId, progressStats);
    }
    
    private CountdownResponse calculateCountdown(Long studyPlanId, ProgressStatsResponse progressStats) {
        com.studyplanner.model.StudyPlan studyPlan = studyPlanRepository.findById(studyPlanId)
                .orElseThrow(() -> new RuntimeException("Study plan not found"));
        
        LocalDate today = LocalDate.now();
        LocalDate examDate = studyPlan.getExamDate();
        
        long daysRemaining = Math.max(0, java.time.temporal.ChronoUnit.DAYS.between(today, examDate));
        long hoursRemaining = daysRemaining * 24;
        
        double progressPercentage = progressStats.getOverallProgress();
        double remainingHours = progressStats.getRemainingHours();
        
        double requiredDailyHours = daysRemaining > 0 ? remainingHours / daysRemaining : 0.0;
        boolean isBehindSchedule = requiredDailyHours > studyPlan.getDailyStudyHours() * 1.5;
        
        String motivationalMessage = generateMotivationalMessage(daysRemaining, progressPercentage, isBehindSchedule);
        
        CountdownResponse countdown = new CountdownResponse();
        countdown.setDaysRemaining(daysRemaining);
        countdown.setHoursRemaining(hoursRemaining);
        countdown.setProgressPercentage(progressPercentage);
        countdown.setRequiredDailyHours(requiredDailyHours);
        countdown.setIsBehindSchedule(isBehindSchedule);
        countdown.setMotivationalMessage(motivationalMessage);
        
        return countdown;
    }
    
    private String generateMotivationalMessage(long daysRemaining, double progress, boolean isBehind) {
        if (daysRemaining < 0) {
            return "Exam date has passed. Keep learning!";
        } else if (daysRemaining == 0) {
            return "Today is the day! You've got this!";
        } else if (daysRemaining <= 7) {
            return "Final week! Stay focused and finish strong!";
        } else if (progress >= 80) {
            return "You're doing great! Keep up the momentum!";
        } else if (isBehind) {
            return "You're behind schedule. Time to step up!";
        } else if (progress >= 50) {
            return "Halfway there! Keep pushing forward!";
        } else {
            return "Every step counts. Keep going!";
        }
    }
    
    private DailyScheduleResponse mapScheduleToResponse(DailySchedule schedule) {
        DailyScheduleResponse response = new DailyScheduleResponse();
        response.setId(schedule.getId());
        response.setDate(schedule.getDate());
        response.setSubjectName(schedule.getSubject().getName());
        response.setChapterName(schedule.getChapter().getName());
        response.setChapterNumber(schedule.getChapter().getChapterNumber());
        response.setScheduledHours(schedule.getScheduledHours());
        response.setStatus(schedule.getStatus());
        response.setChapterId(schedule.getChapter().getId());
        return response;
    }
}

