package com.studyplanner.service;

import com.studyplanner.dto.TimerSessionRequest;
import com.studyplanner.dto.TimerSessionResponse;
import com.studyplanner.model.DailySchedule;
import com.studyplanner.model.StudySession;
import com.studyplanner.model.StudyTimerSession;
import com.studyplanner.repository.DailyScheduleRepository;
import com.studyplanner.repository.StudySessionRepository;
import com.studyplanner.repository.StudyTimerSessionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TimerService {
    
    private final StudyTimerSessionRepository timerSessionRepository;
    private final DailyScheduleRepository dailyScheduleRepository;
    private final StudySessionRepository studySessionRepository;
    private final StudyStatisticsService statisticsService;
    private final StreakService streakService;
    
    @Transactional
    public TimerSessionResponse startTimer(TimerSessionRequest request) {
        // Check if there's already an active timer for this plan
        DailySchedule dailySchedule = dailyScheduleRepository.findById(request.getDailyScheduleId())
                .orElseThrow(() -> new RuntimeException("Daily schedule not found"));
        
        // Cancel any existing active timers for this plan
        timerSessionRepository.findActiveByPlanId(dailySchedule.getStudyPlan().getId())
                .ifPresent(existing -> {
                    existing.setStatus("CANCELLED");
                    timerSessionRepository.save(existing);
                });
        
        StudyTimerSession timerSession = new StudyTimerSession();
        timerSession.setDailySchedule(dailySchedule);
        timerSession.setStartTime(LocalDateTime.now());
        timerSession.setDurationMinutes(request.getDurationMinutes());
        timerSession.setStatus("ACTIVE");
        
        timerSession = timerSessionRepository.save(timerSession);
        return mapToResponse(timerSession);
    }
    
    @Transactional
    public TimerSessionResponse pauseTimer(Long timerId) {
        StudyTimerSession timerSession = timerSessionRepository.findById(timerId)
                .orElseThrow(() -> new RuntimeException("Timer session not found"));
        
        if (!"ACTIVE".equals(timerSession.getStatus())) {
            throw new RuntimeException("Timer is not active");
        }
        
        timerSession.setPausedAt(LocalDateTime.now());
        timerSession.setStatus("PAUSED");
        timerSession = timerSessionRepository.save(timerSession);
        
        return mapToResponse(timerSession);
    }
    
    @Transactional
    public TimerSessionResponse resumeTimer(Long timerId) {
        StudyTimerSession timerSession = timerSessionRepository.findById(timerId)
                .orElseThrow(() -> new RuntimeException("Timer session not found"));
        
        if (!"PAUSED".equals(timerSession.getStatus())) {
            throw new RuntimeException("Timer is not paused");
        }
        
        // Calculate elapsed time and adjust start time
        if (timerSession.getPausedAt() != null) {
            Duration pausedDuration = Duration.between(timerSession.getStartTime(), timerSession.getPausedAt());
            timerSession.setStartTime(LocalDateTime.now().minus(pausedDuration));
            timerSession.setPausedAt(null);
        }
        
        timerSession.setStatus("ACTIVE");
        timerSession = timerSessionRepository.save(timerSession);
        
        return mapToResponse(timerSession);
    }
    
    @Transactional
    public TimerSessionResponse completeTimer(Long timerId) {
        StudyTimerSession timerSession = timerSessionRepository.findById(timerId)
                .orElseThrow(() -> new RuntimeException("Timer session not found"));
        
        if ("COMPLETED".equals(timerSession.getStatus())) {
            throw new RuntimeException("Timer already completed");
        }
        
        LocalDateTime endTime = LocalDateTime.now();
        LocalDateTime actualStartTime = timerSession.getStartTime();
        
        if (timerSession.getPausedAt() != null) {
            // If paused, calculate actual study time
            actualStartTime = timerSession.getPausedAt();
        }
        
        Duration duration = Duration.between(actualStartTime, endTime);
        double actualHours = duration.toMinutes() / 60.0;
        
        // Create study session record
        StudySession studySession = new StudySession();
        studySession.setDailySchedule(timerSession.getDailySchedule());
        studySession.setStartTime(actualStartTime);
        studySession.setEndTime(endTime);
        studySession.setActualHours(actualHours);
        studySessionRepository.save(studySession);
        
        // Update statistics
        statisticsService.recordStudySession(
            timerSession.getDailySchedule().getStudyPlan().getUser().getId(),
            timerSession.getDailySchedule().getStudyPlan().getId(),
            actualHours
        );
        
        // Update streak
        streakService.updateStreak(
            timerSession.getDailySchedule().getStudyPlan().getUser().getId(),
            timerSession.getDailySchedule().getStudyPlan().getId()
        );
        
        timerSession.setStatus("COMPLETED");
        timerSession = timerSessionRepository.save(timerSession);
        
        return mapToResponse(timerSession);
    }
    
    public TimerSessionResponse getActiveTimer(Long planId) {
        return timerSessionRepository.findActiveByPlanId(planId)
                .map(this::mapToResponse)
                .orElse(null);
    }
    
    public List<TimerSessionResponse> getTimerHistory(Long planId) {
        return timerSessionRepository.findByPlanId(planId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }
    
    private TimerSessionResponse mapToResponse(StudyTimerSession timerSession) {
        TimerSessionResponse response = new TimerSessionResponse();
        response.setId(timerSession.getId());
        response.setDailyScheduleId(timerSession.getDailySchedule().getId());
        response.setStartTime(timerSession.getStartTime());
        response.setPausedAt(timerSession.getPausedAt());
        response.setDurationMinutes(timerSession.getDurationMinutes());
        response.setStatus(timerSession.getStatus());
        
        // Calculate remaining seconds
        if ("ACTIVE".equals(timerSession.getStatus()) && timerSession.getStartTime() != null) {
            LocalDateTime now = LocalDateTime.now();
            LocalDateTime endTime = timerSession.getStartTime().plusMinutes(timerSession.getDurationMinutes());
            if (timerSession.getPausedAt() != null) {
                // If paused, calculate from paused time
                Duration elapsed = Duration.between(timerSession.getStartTime(), timerSession.getPausedAt());
                endTime = timerSession.getStartTime().plusMinutes(timerSession.getDurationMinutes());
                long remaining = Duration.between(now, endTime.plus(elapsed)).getSeconds();
                response.setRemainingSeconds(Math.max(0, remaining));
            } else {
                long remaining = Duration.between(now, endTime).getSeconds();
                response.setRemainingSeconds(Math.max(0, remaining));
            }
        } else if ("PAUSED".equals(timerSession.getStatus()) && timerSession.getPausedAt() != null) {
            LocalDateTime endTime = timerSession.getStartTime().plusMinutes(timerSession.getDurationMinutes());
            Duration elapsed = Duration.between(timerSession.getStartTime(), timerSession.getPausedAt());
            long remaining = timerSession.getDurationMinutes() * 60L - elapsed.getSeconds();
            response.setRemainingSeconds(Math.max(0, remaining));
        } else {
            response.setRemainingSeconds(timerSession.getDurationMinutes() * 60L);
        }
        
        response.setChapterName(timerSession.getDailySchedule().getChapter().getName());
        response.setSubjectName(timerSession.getDailySchedule().getSubject().getName());
        
        return response;
    }
}

