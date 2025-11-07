package com.studyplanner.service;

import com.studyplanner.model.StudyPlan;
import com.studyplanner.model.StudyStreak;
import com.studyplanner.model.User;
import com.studyplanner.repository.StudyPlanRepository;
import com.studyplanner.repository.StudyStreakRepository;
import com.studyplanner.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
@RequiredArgsConstructor
public class StreakService {
    
    private final StudyStreakRepository streakRepository;
    private final UserRepository userRepository;
    private final StudyPlanRepository studyPlanRepository;
    
    @Transactional
    public void updateStreak(Long userId, Long studyPlanId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        StudyPlan studyPlan = studyPlanRepository.findById(studyPlanId)
                .orElseThrow(() -> new RuntimeException("Study plan not found"));
        
        StudyStreak streak = streakRepository.findByUserIdAndStudyPlanId(userId, studyPlanId)
                .orElse(new StudyStreak());
        
        if (streak.getId() == null) {
            streak.setUser(user);
            streak.setStudyPlan(studyPlan);
            streak.setCurrentStreak(0);
            streak.setLongestStreak(0);
            streak.setTotalStudyDays(0);
        }
        
        LocalDate today = LocalDate.now();
        LocalDate lastStudyDate = streak.getLastStudyDate();
        
        if (lastStudyDate == null) {
            // First study session
            streak.setCurrentStreak(1);
            streak.setLongestStreak(1);
            streak.setTotalStudyDays(1);
            streak.setLastStudyDate(today);
        } else {
            long daysBetween = ChronoUnit.DAYS.between(lastStudyDate, today);
            
            if (daysBetween == 0) {
                // Same day - no change to streak
                // But increment total study days if not already counted today
            } else if (daysBetween == 1) {
                // Consecutive day - increment streak
                streak.setCurrentStreak(streak.getCurrentStreak() + 1);
                if (streak.getCurrentStreak() > streak.getLongestStreak()) {
                    streak.setLongestStreak(streak.getCurrentStreak());
                }
                streak.setTotalStudyDays(streak.getTotalStudyDays() + 1);
                streak.setLastStudyDate(today);
            } else {
                // Streak broken - reset to 1
                streak.setCurrentStreak(1);
                streak.setTotalStudyDays(streak.getTotalStudyDays() + 1);
                streak.setLastStudyDate(today);
            }
        }
        
        streakRepository.save(streak);
    }
    
    public StudyStreak getStreak(Long userId, Long studyPlanId) {
        return streakRepository.findByUserIdAndStudyPlanId(userId, studyPlanId).orElse(null);
    }
    
    public List<StudyStreak> getAllStreaks(Long userId) {
        return streakRepository.findByUserId(userId);
    }
}

