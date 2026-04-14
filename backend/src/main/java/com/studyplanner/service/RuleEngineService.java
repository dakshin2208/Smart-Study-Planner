package com.studyplanner.service;

import com.studyplanner.dto.ai.DailyPlanDTO;
import com.studyplanner.dto.ai.StudyPlanResponseDTO;
import com.studyplanner.dto.ai.TaskDTO;
import com.studyplanner.model.Chapter;
import com.studyplanner.model.DailySchedule;
import com.studyplanner.model.StudyPlan;
import com.studyplanner.model.Subject;
import com.studyplanner.repository.ChapterRepository;
import com.studyplanner.repository.DailyScheduleRepository;
import com.studyplanner.repository.SubjectRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
@RequiredArgsConstructor
public class RuleEngineService {

    private static final Logger log = LoggerFactory.getLogger(RuleEngineService.class);

    private final DailyScheduleRepository dailyScheduleRepository;
    private final ChapterRepository chapterRepository;
    private final SubjectRepository subjectRepository;

    @Transactional
    public void validateAndSavePlan(StudyPlan studyPlan, StudyPlanResponseDTO aiResponse) {
        // Increment version
        int newVersion = (studyPlan.getCurrentVersion() != null ? studyPlan.getCurrentVersion() : 0) + 1;
        studyPlan.setCurrentVersion(newVersion);

        if (aiResponse == null || aiResponse.getDailyPlan() == null || aiResponse.getDailyPlan().isEmpty()) {
            log.warn("AI response is empty, generating fallback plan for version {}", newVersion);
            generateFallbackPlan(studyPlan, newVersion);
            return;
        }

        // 1. Fetch all subjects and chapters for this study plan
        List<Subject> subjects = subjectRepository.findByStudyPlanId(studyPlan.getId());
        Map<String, Subject> subjectMap = subjects.stream()
                .collect(Collectors.toMap(s -> s.getName().toLowerCase(), s -> s));

        List<Chapter> chapters = subjects.stream()
                .flatMap(s -> s.getChapters().stream())
                .collect(Collectors.toList());
        
        Map<String, Chapter> chapterMap = chapters.stream()
                .collect(Collectors.toMap(
                        c -> (c.getSubject().getName() + "|" + c.getName()).toLowerCase(),
                        c -> c,
                        (existing, replacement) -> existing
                ));

        Set<Long> completedChapterIds = chapters.stream()
                .filter(c -> "COMPLETED".equals(c.getStatus()))
                .map(Chapter::getId)
                .collect(Collectors.toSet());

        double maxDailyHours = studyPlan.getDailyStudyHours();
        List<DailySchedule> schedulesToSave = new ArrayList<>();

        // 4. Process AI response with rules
        for (DailyPlanDTO dayPlan : aiResponse.getDailyPlan()) {
            LocalDate date;
            try {
                date = LocalDate.parse(dayPlan.getDate());
            } catch (Exception e) {
                log.warn("Invalid date format in AI response: {}", dayPlan.getDate());
                continue;
            }

            double totalHoursScheduledToday = 0;

            for (TaskDTO task : dayPlan.getTasks()) {
                if (task.getSubject() == null || task.getChapter() == null) continue;

                String key = (task.getSubject() + "|" + task.getChapter()).toLowerCase();
                Chapter chapter = chapterMap.get(key);
                Subject subject = subjectMap.get(task.getSubject().toLowerCase());

                if (chapter == null || subject == null) {
                    log.warn("Skipping unknown subject/chapter: {} / {}", task.getSubject(), task.getChapter());
                    continue;
                }

                if (completedChapterIds.contains(chapter.getId())) continue;

                double duration = task.getDurationHours();
                if (duration <= 0) continue;

                if (totalHoursScheduledToday + duration > maxDailyHours) {
                    duration = maxDailyHours - totalHoursScheduledToday;
                    if (duration <= 0) continue;
                }

                DailySchedule schedule = new DailySchedule();
                schedule.setStudyPlan(studyPlan);
                schedule.setDate(date);
                schedule.setSubject(subject);
                schedule.setChapter(chapter);
                schedule.setScheduledHours(duration);
                schedule.setVersion(newVersion);
                schedule.setStatus("PENDING");
                schedule.setIsFallback(false);

                schedulesToSave.add(schedule);
                totalHoursScheduledToday += duration;
            }
        }

        if (schedulesToSave.isEmpty()) {
            log.warn("No valid tasks found in AI response, generating fallback plan");
            generateFallbackPlan(studyPlan, newVersion);
        } else {
            dailyScheduleRepository.saveAll(schedulesToSave);
            log.info("Saved {} daily schedules for version {}", schedulesToSave.size(), newVersion);
        }
    }

    @Transactional
    public void generateFallbackPlan(StudyPlan studyPlan, int version) {
        log.info("Generating advanced fallback plan for StudyPlan {}, version {}", studyPlan.getId(), version);
        
        List<Subject> subjects = subjectRepository.findByStudyPlanId(studyPlan.getId());
        List<Chapter> incompleteChapters = subjects.stream()
                .flatMap(s -> s.getChapters().stream())
                .filter(c -> !"COMPLETED".equals(c.getStatus()))
                .collect(Collectors.toList());

        if (incompleteChapters.isEmpty()) {
            log.info("No incomplete chapters to schedule");
            return;
        }

        // Advanced Sorting: Exam Date (earlier first) -> Difficulty (higher first)
        incompleteChapters.sort((c1, c2) -> {
            LocalDate d1 = c1.getSubject().getExamDate() != null ? c1.getSubject().getExamDate() : studyPlan.getExamDate();
            LocalDate d2 = c2.getSubject().getExamDate() != null ? c2.getSubject().getExamDate() : studyPlan.getExamDate();
            
            if (d1 == null && d2 == null) return 0;
            if (d1 == null) return 1;
            if (d2 == null) return -1;
            
            int dateComp = d1.compareTo(d2);
            if (dateComp != 0) return dateComp;
            
            Integer diff1 = c1.getSubject().getDifficultyLevel() != null ? c1.getSubject().getDifficultyLevel() : 3;
            Integer diff2 = c2.getSubject().getDifficultyLevel() != null ? c2.getSubject().getDifficultyLevel() : 3;
            return diff2.compareTo(diff1); 
        });

        LocalDate startDate = LocalDate.now();
        LocalDate endDate = studyPlan.getExamDate();
        if (endDate == null || endDate.isBefore(startDate)) {
            endDate = startDate.plusDays(30); 
        }

        List<DailySchedule> schedules = new ArrayList<>();
        double dailyHoursLimit = studyPlan.getDailyStudyHours() != null ? studyPlan.getDailyStudyHours() : 4.0;
        
        LocalDate currentDate = startDate;
        
        int chapterIdx = 0;
        while (chapterIdx < incompleteChapters.size() && !currentDate.isAfter(endDate)) {
            double hoursToday = 0;
            Map<Long, Double> subjectHoursToday = new HashMap<>();

            while (chapterIdx < incompleteChapters.size() && hoursToday < dailyHoursLimit) {
                Chapter chapter = incompleteChapters.get(chapterIdx);
                double needed = chapter.getEstimatedHours() != null ? chapter.getEstimatedHours() : 2.0;
                Long subjectId = chapter.getSubject().getId();
                
                // Constraint: Avoid subject overload (>3 hours/day) if other subjects available
                double currentSubHours = subjectHoursToday.getOrDefault(subjectId, 0.0);
                if (currentSubHours >= 3.0 && hasOtherSubjects(incompleteChapters, chapterIdx, subjectId)) {
                    int nextSubIdx = findNextSubject(incompleteChapters, chapterIdx, subjectId);
                    if (nextSubIdx != -1) {
                        chapter = incompleteChapters.get(nextSubIdx);
                        needed = chapter.getEstimatedHours() != null ? chapter.getEstimatedHours() : 2.0;
                        subjectId = chapter.getSubject().getId();
                        
                        // We'll "jump" to this chapter for today, but we need to track it as 'used'
                        // Simplified: we'll swap it to chapterIdx and move on.
                        java.util.Collections.swap(incompleteChapters, chapterIdx, nextSubIdx);
                    } else {
                        break; 
                    }
                }

                if (hoursToday + needed <= dailyHoursLimit) {
                    DailySchedule schedule = new DailySchedule();
                    schedule.setStudyPlan(studyPlan);
                    schedule.setDate(currentDate);
                    schedule.setSubject(chapter.getSubject());
                    schedule.setChapter(chapter);
                    schedule.setScheduledHours(needed);
                    schedule.setVersion(version);
                    schedule.setStatus("PENDING");
                    schedule.setIsFallback(true);
                    
                    schedules.add(schedule);
                    
                    hoursToday += needed;
                    subjectHoursToday.put(subjectId, currentSubHours + needed);
                    chapterIdx++;
                } else {
                    break; 
                }
            }
            currentDate = currentDate.plusDays(1);
        }

        if (!schedules.isEmpty()) {
            dailyScheduleRepository.saveAll(schedules);
            log.info("Saved {} advanced fallback daily schedules", schedules.size());
        }
    }

    private boolean hasOtherSubjects(List<Chapter> chapters, int startIdx, Long currentSubId) {
        for (int i = startIdx; i < chapters.size(); i++) {
            if (!chapters.get(i).getSubject().getId().equals(currentSubId)) return true;
        }
        return false;
    }

    private int findNextSubject(List<Chapter> chapters, int startIdx, Long currentSubId) {
        for (int i = startIdx; i < chapters.size(); i++) {
            if (!chapters.get(i).getSubject().getId().equals(currentSubId)) return i;
        }
        return -1;
    }
}
