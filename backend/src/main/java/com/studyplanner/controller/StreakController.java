package com.studyplanner.controller;

import com.studyplanner.dto.StreakResponse;
import com.studyplanner.model.StudyStreak;
import com.studyplanner.service.StreakService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/streaks")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:3000")
public class StreakController {
    
    private final StreakService streakService;
    
    @GetMapping("/{planId}")
    public ResponseEntity<StreakResponse> getStreak(@PathVariable Long planId, @RequestParam Long userId) {
        StudyStreak streak = streakService.getStreak(userId, planId);
        
        if (streak == null) {
            StreakResponse response = new StreakResponse();
            response.setCurrentStreak(0);
            response.setLongestStreak(0);
            response.setTotalStudyDays(0);
            response.setLastStudyDate(null);
            response.setMotivationalMessage("Start studying to build your streak!");
            return ResponseEntity.ok(response);
        }
        
        StreakResponse response = new StreakResponse();
        response.setCurrentStreak(streak.getCurrentStreak());
        response.setLongestStreak(streak.getLongestStreak());
        response.setTotalStudyDays(streak.getTotalStudyDays());
        response.setLastStudyDate(streak.getLastStudyDate() != null 
                ? streak.getLastStudyDate().format(DateTimeFormatter.ISO_DATE) 
                : null);
        response.setMotivationalMessage(generateMotivationalMessage(streak.getCurrentStreak()));
        
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<StreakResponse>> getAllStreaks(@PathVariable Long userId) {
        List<StudyStreak> streaks = streakService.getAllStreaks(userId);
        List<StreakResponse> responses = streaks.stream()
                .map(s -> {
                    StreakResponse r = new StreakResponse();
                    r.setCurrentStreak(s.getCurrentStreak());
                    r.setLongestStreak(s.getLongestStreak());
                    r.setTotalStudyDays(s.getTotalStudyDays());
                    r.setLastStudyDate(s.getLastStudyDate() != null 
                            ? s.getLastStudyDate().format(DateTimeFormatter.ISO_DATE) 
                            : null);
                    r.setMotivationalMessage(generateMotivationalMessage(s.getCurrentStreak()));
                    return r;
                })
                .collect(Collectors.toList());
        return ResponseEntity.ok(responses);
    }
    
    private String generateMotivationalMessage(int streak) {
        if (streak == 0) {
            return "Start studying to build your streak!";
        } else if (streak < 7) {
            return "Great start! Keep it up!";
        } else if (streak < 30) {
            return "You're on fire! Don't stop now!";
        } else {
            return "Incredible dedication! You're unstoppable!";
        }
    }
}

