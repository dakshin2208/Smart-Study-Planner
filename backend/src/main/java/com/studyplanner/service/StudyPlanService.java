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

    @Transactional
    public SubjectResponse addSubject(CreateSubjectRequest request) {
        StudyPlan studyPlan = studyPlanRepository.findById(request.getStudyPlanId())
                .orElseThrow(() -> new RuntimeException("Study plan not found"));

        Subject subject = new Subject();
        subject.setStudyPlan(studyPlan);
        subject.setName(request.getName());
        subject.setExamDate(request.getExamDate());
        subject.setDifficultyLevel(request.getDifficultyLevel() != null ? request.getDifficultyLevel() : 3);
        subject.setTotalChapters(request.getChapters().size());
        subject = subjectRepository.save(subject);

        for (CreateSubjectRequest.ChapterInput chapterInput : request.getChapters()) {
            Chapter chapter = new Chapter();
            chapter.setSubject(subject);
            chapter.setName(chapterInput.getName());
            chapter.setChapterNumber(chapterInput.getOrder());
            chapter.setEstimatedHours(chapterInput.getEstimatedHours());
            chapterRepository.save(chapter);
        }

        return mapSubjectToResponse(subject);
    }

    private StudyPlanResponse mapToResponse(StudyPlan studyPlan) {
        StudyPlanResponse response = new StudyPlanResponse();
        response.setId(studyPlan.getId());
        if (studyPlan.getUser() != null) {
            response.setUserId(studyPlan.getUser().getId());
        }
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

    private void generateSchedule(StudyPlan studyPlan, List<Chapter> chapters, LocalDate examDate, Double dailyHours) {
        LocalDate today = LocalDate.now();
        long totalDays = ChronoUnit.DAYS.between(today, examDate);
        
        if (totalDays <= 0) {
            return; // Or handle as error
        }
        
        // Calculate total hours needed
        double totalHoursNeeded = chapters.stream()
                .mapToDouble(Chapter::getEstimatedHours)
                .sum();
        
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
                
                if (chapterHours <= remainingHoursToday) {
                    DailySchedule schedule = new DailySchedule();
                    schedule.setStudyPlan(studyPlan);
                    schedule.setDate(currentDate);
                    schedule.setSubject(cws.subject);
                    schedule.setChapter(chapter);
                    schedule.setScheduledHours(chapterHours);
                    schedule.setVersion(1);
                    schedule.setStatus("PENDING");
                    dailyScheduleRepository.save(schedule);
                    
                    remainingHoursToday -= chapterHours;
                    chapterIndex++;
                } else {
                    DailySchedule schedule = new DailySchedule();
                    schedule.setStudyPlan(studyPlan);
                    schedule.setDate(currentDate);
                    schedule.setSubject(cws.subject);
                    schedule.setChapter(chapter);
                    schedule.setScheduledHours(remainingHoursToday);
                    schedule.setVersion(1);
                    schedule.setStatus("PENDING");
                    dailyScheduleRepository.save(schedule);
                    break;
                }
            }
            currentDate = currentDate.plusDays(1);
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

