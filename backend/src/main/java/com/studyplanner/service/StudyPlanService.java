package com.studyplanner.service;

import com.studyplanner.dto.*;
import com.studyplanner.model.*;
import com.studyplanner.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class StudyPlanService {
    
    private final StudyPlanRepository studyPlanRepository;
    private final SubjectRepository subjectRepository;
    private final ChapterRepository chapterRepository;
    private final DailyScheduleRepository dailyScheduleRepository;
    private final UserRepository userRepository;
    private final ProgressCalculationService progressCalculationService;
    
    @Transactional
    public StudyPlanResponse createStudyPlan(CreateStudyPlanRequest request) {
        // Get user
        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        // Create study plan
        StudyPlan studyPlan = new StudyPlan();
        studyPlan.setUser(user);
        studyPlan.setExamDate(request.getExamDate());
        studyPlan.setDailyStudyHours(request.getDailyStudyHours());
        studyPlan = studyPlanRepository.save(studyPlan);
        
        // Create subjects and chapters
        List<Subject> subjects = new ArrayList<>();
        List<Chapter> allChapters = new ArrayList<>();
        
        for (CreateStudyPlanRequest.SubjectInput subjectInput : request.getSubjects()) {
            Subject subject = new Subject();
            subject.setStudyPlan(studyPlan);
            subject.setName(subjectInput.getName());
            subject.setTotalChapters(subjectInput.getTotalChapters());
            subject = subjectRepository.save(subject);
            subjects.add(subject);
            
            // Create chapters for this subject
            for (int i = 1; i <= subjectInput.getTotalChapters(); i++) {
                Chapter chapter = new Chapter();
                chapter.setSubject(subject);
                chapter.setName("Chapter " + i);
                chapter.setChapterNumber(i);
                chapter.setEstimatedHours(subjectInput.getHoursPerChapter());
                chapter = chapterRepository.save(chapter);
                allChapters.add(chapter);
            }
        }
        
        // Generate daily schedule
        generateSchedule(studyPlan, allChapters, request.getExamDate(), request.getDailyStudyHours());
        
        // Return response
        return mapToResponse(studyPlan);
    }
    
    private void generateSchedule(StudyPlan studyPlan, List<Chapter> chapters, LocalDate examDate, Double dailyHours) {
        LocalDate today = LocalDate.now();
        long totalDays = ChronoUnit.DAYS.between(today, examDate);
        
        if (totalDays <= 0) {
            throw new IllegalArgumentException("Exam date must be in the future");
        }
        
        // Calculate total hours needed
        double totalHoursNeeded = chapters.stream()
                .mapToDouble(Chapter::getEstimatedHours)
                .sum();
        
        double availableHours = totalDays * dailyHours;
        
        if (availableHours < totalHoursNeeded) {
            // Adjust: distribute proportionally or warn
            // For now, we'll distribute what we can
        }
        
        // Sort chapters by subject to balance distribution
        Map<Subject, List<Chapter>> chaptersBySubject = chapters.stream()
                .collect(Collectors.groupingBy(Chapter::getSubject));
        
        // Create a list of all chapters with their subjects
        List<ChapterWithSubject> chapterList = new ArrayList<>();
        for (Chapter chapter : chapters) {
            chapterList.add(new ChapterWithSubject(chapter, chapter.getSubject()));
        }
        
        // Distribute chapters across days
        int chapterIndex = 0;
        LocalDate currentDate = today;
        
        while (currentDate.isBefore(examDate) && chapterIndex < chapterList.size()) {
            double remainingHoursToday = dailyHours;
            
            while (remainingHoursToday > 0 && chapterIndex < chapterList.size()) {
                ChapterWithSubject cws = chapterList.get(chapterIndex);
                Chapter chapter = cws.chapter;
                double chapterHours = chapter.getEstimatedHours();
                
                // If chapter fits in remaining time, schedule it fully
                if (chapterHours <= remainingHoursToday) {
                    DailySchedule schedule = new DailySchedule();
                    schedule.setStudyPlan(studyPlan);
                    schedule.setDate(currentDate);
                    schedule.setSubject(cws.subject);
                    schedule.setChapter(chapter);
                    schedule.setScheduledHours(chapterHours);
                    dailyScheduleRepository.save(schedule);
                    
                    remainingHoursToday -= chapterHours;
                    chapterIndex++;
                } else {
                    // Split chapter across multiple days if needed
                    // For simplicity, we'll schedule partial hours
                    DailySchedule schedule = new DailySchedule();
                    schedule.setStudyPlan(studyPlan);
                    schedule.setDate(currentDate);
                    schedule.setSubject(cws.subject);
                    schedule.setChapter(chapter);
                    schedule.setScheduledHours(remainingHoursToday);
                    dailyScheduleRepository.save(schedule);
                    
                    // Update chapter's remaining hours (we'll track this differently)
                    // For now, just move to next day
                    break;
                }
            }
            
            currentDate = currentDate.plusDays(1);
        }
        
        // Handle any remaining chapters by distributing them evenly
        if (chapterIndex < chapterList.size()) {
            // Distribute remaining chapters across remaining days
            List<ChapterWithSubject> remaining = chapterList.subList(chapterIndex, chapterList.size());
            int remainingDays = (int) ChronoUnit.DAYS.between(currentDate, examDate);
            
            if (remainingDays > 0) {
                int chaptersPerDay = (int) Math.ceil((double) remaining.size() / remainingDays);
                int currentRemainingIndex = 0;
                
                while (currentDate.isBefore(examDate) && currentRemainingIndex < remaining.size()) {
                    double hoursUsed = 0;
                    int chaptersScheduled = 0;
                    
                    while (hoursUsed < dailyHours && currentRemainingIndex < remaining.size() && chaptersScheduled < chaptersPerDay) {
                        ChapterWithSubject cws = remaining.get(currentRemainingIndex);
                        double hoursToSchedule = Math.min(cws.chapter.getEstimatedHours(), dailyHours - hoursUsed);
                        
                        DailySchedule schedule = new DailySchedule();
                        schedule.setStudyPlan(studyPlan);
                        schedule.setDate(currentDate);
                        schedule.setSubject(cws.subject);
                        schedule.setChapter(cws.chapter);
                        schedule.setScheduledHours(hoursToSchedule);
                        dailyScheduleRepository.save(schedule);
                        
                        hoursUsed += hoursToSchedule;
                        currentRemainingIndex++;
                        chaptersScheduled++;
                    }
                    
                    currentDate = currentDate.plusDays(1);
                }
            }
        }
    }
    
    private static class ChapterWithSubject {
        Chapter chapter;
        Subject subject;
        
        ChapterWithSubject(Chapter chapter, Subject subject) {
            this.chapter = chapter;
            this.subject = subject;
        }
    }
    
    public StudyPlanResponse getStudyPlan(Long id) {
        StudyPlan studyPlan = studyPlanRepository.findByIdWithSubjects(id)
                .orElseThrow(() -> new RuntimeException("Study plan not found"));
        return mapToResponse(studyPlan);
    }
    
    private StudyPlanResponse mapToResponse(StudyPlan studyPlan) {
        StudyPlanResponse response = new StudyPlanResponse();
        response.setId(studyPlan.getId());
        response.setUserId(studyPlan.getUser().getId());
        response.setExamDate(studyPlan.getExamDate());
        response.setDailyStudyHours(studyPlan.getDailyStudyHours());
        response.setCreatedAt(studyPlan.getCreatedAt());
        response.setStatus(studyPlan.getStatus());
        
        List<SubjectResponse> subjectResponses = studyPlan.getSubjects().stream()
                .map(this::mapSubjectToResponse)
                .collect(Collectors.toList());
        response.setSubjects(subjectResponses);
        
        return response;
    }
    
    private SubjectResponse mapSubjectToResponse(Subject subject) {
        SubjectResponse response = new SubjectResponse();
        response.setId(subject.getId());
        response.setName(subject.getName());
        response.setTotalChapters(subject.getTotalChapters());
        
        List<ChapterResponse> chapterResponses = subject.getChapters().stream()
                .map(this::mapChapterToResponse)
                .collect(Collectors.toList());
        response.setChapters(chapterResponses);
        
        return response;
    }
    
    private ChapterResponse mapChapterToResponse(Chapter chapter) {
        ChapterResponse response = new ChapterResponse();
        response.setId(chapter.getId());
        response.setName(chapter.getName());
        response.setChapterNumber(chapter.getChapterNumber());
        response.setEstimatedHours(chapter.getEstimatedHours());
        response.setStatus(chapter.getStatus());
        response.setCompletedAt(chapter.getCompletedAt());
        return response;
    }
}

