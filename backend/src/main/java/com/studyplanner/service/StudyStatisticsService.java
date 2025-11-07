package com.studyplanner.service;

import com.studyplanner.model.StudyPlan;
import com.studyplanner.model.StudyStatistics;
import com.studyplanner.model.User;
import com.studyplanner.repository.StudyPlanRepository;
import com.studyplanner.repository.StudyStatisticsRepository;
import com.studyplanner.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Service
@RequiredArgsConstructor
public class StudyStatisticsService {
    
    private final StudyStatisticsRepository statisticsRepository;
    private final UserRepository userRepository;
    private final StudyPlanRepository studyPlanRepository;
    
    @Transactional
    public void recordStudySession(Long userId, Long studyPlanId, Double hours) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        StudyPlan studyPlan = studyPlanRepository.findById(studyPlanId)
                .orElseThrow(() -> new RuntimeException("Study plan not found"));
        
        LocalDate today = LocalDate.now();
        StudyStatistics stats = statisticsRepository
                .findByUserIdAndStudyPlanIdAndDate(userId, studyPlanId, today)
                .orElse(new StudyStatistics());
        
        if (stats.getId() == null) {
            stats.setUser(user);
            stats.setStudyPlan(studyPlan);
            stats.setDate(today);
            stats.setHoursStudied(0.0);
            stats.setSessionsCount(0);
            stats.setChaptersCompleted(0);
        }
        
        stats.setHoursStudied(stats.getHoursStudied() + hours);
        stats.setSessionsCount(stats.getSessionsCount() + 1);
        
        statisticsRepository.save(stats);
    }
    
    @Transactional
    public void recordChapterCompletion(Long userId, Long studyPlanId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        StudyPlan studyPlan = studyPlanRepository.findById(studyPlanId)
                .orElseThrow(() -> new RuntimeException("Study plan not found"));
        
        LocalDate today = LocalDate.now();
        StudyStatistics stats = statisticsRepository
                .findByUserIdAndStudyPlanIdAndDate(userId, studyPlanId, today)
                .orElse(new StudyStatistics());
        
        if (stats.getId() == null) {
            stats.setUser(user);
            stats.setStudyPlan(studyPlan);
            stats.setDate(today);
            stats.setHoursStudied(0.0);
            stats.setSessionsCount(0);
            stats.setChaptersCompleted(0);
        }
        
        stats.setChaptersCompleted(stats.getChaptersCompleted() + 1);
        
        statisticsRepository.save(stats);
    }
}

