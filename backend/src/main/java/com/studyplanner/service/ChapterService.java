package com.studyplanner.service;

import com.studyplanner.model.Chapter;
import com.studyplanner.model.DailySchedule;
import com.studyplanner.repository.ChapterRepository;
import com.studyplanner.repository.DailyScheduleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ChapterService {
    
    private final ChapterRepository chapterRepository;
    private final DailyScheduleRepository dailyScheduleRepository;
    private final RevisionService revisionService;
    private final StudyStatisticsService statisticsService;
    private final StreakService streakService;
    
    @Transactional
    public void markChapterAsComplete(Long chapterId) {
        Chapter chapter = chapterRepository.findById(chapterId)
                .orElseThrow(() -> new RuntimeException("Chapter not found"));
        
        chapter.setStatus("COMPLETED");
        chapter.setCompletedAt(LocalDateTime.now());
        chapterRepository.save(chapter);
        
        // Update related daily schedules
        List<DailySchedule> schedules = dailyScheduleRepository.findByChapterId(chapterId);
        for (DailySchedule schedule : schedules) {
            schedule.setStatus("COMPLETED");
            dailyScheduleRepository.save(schedule);
        }
        
        // Auto-schedule revision
        try {
            Long userId = chapter.getSubject().getStudyPlan().getUser().getId();
            revisionService.scheduleRevision(chapterId, userId);
        } catch (Exception e) {
            // Log but don't fail if revision scheduling fails
            System.err.println("Failed to schedule revision: " + e.getMessage());
        }
        
        // Update statistics
        try {
            Long userId = chapter.getSubject().getStudyPlan().getUser().getId();
            Long studyPlanId = chapter.getSubject().getStudyPlan().getId();
            statisticsService.recordChapterCompletion(userId, studyPlanId);
        } catch (Exception e) {
            System.err.println("Failed to update statistics: " + e.getMessage());
        }
        
        // Update streak
        try {
            Long userId = chapter.getSubject().getStudyPlan().getUser().getId();
            Long studyPlanId = chapter.getSubject().getStudyPlan().getId();
            streakService.updateStreak(userId, studyPlanId);
        } catch (Exception e) {
            System.err.println("Failed to update streak: " + e.getMessage());
        }
    }
}

