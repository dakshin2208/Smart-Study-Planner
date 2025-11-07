package com.studyplanner.service;

import com.studyplanner.dto.ReminderResponse;
import com.studyplanner.model.DailySchedule;
import com.studyplanner.repository.DailyScheduleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ReminderService {
    
    private final DailyScheduleRepository dailyScheduleRepository;
    
    public ReminderResponse getReminder(Long studyPlanId, LocalDate date) {
        List<DailySchedule> todaySchedules = dailyScheduleRepository
                .findByStudyPlanIdAndDate(studyPlanId, date);
        
        long pendingChapters = todaySchedules.stream()
                .filter(s -> "PENDING".equals(s.getStatus()))
                .count();
        
        ReminderResponse response = new ReminderResponse();
        
        if (pendingChapters > 0) {
            response.setHasReminder(true);
            response.setMessage("You have " + pendingChapters + " chapter(s) scheduled for today. Don't forget to study!");
            response.setPendingChaptersToday((int) pendingChapters);
        } else if (todaySchedules.isEmpty()) {
            response.setHasReminder(true);
            response.setMessage("No study sessions scheduled for today. Take a break or review previous chapters!");
            response.setPendingChaptersToday(0);
        } else {
            response.setHasReminder(false);
            response.setMessage("Great job! All scheduled chapters for today are completed.");
            response.setPendingChaptersToday(0);
        }
        
        return response;
    }
}

