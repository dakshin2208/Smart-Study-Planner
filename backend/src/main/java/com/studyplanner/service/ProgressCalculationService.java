package com.studyplanner.service;

import com.studyplanner.dto.ProgressStatsResponse;
import com.studyplanner.dto.SubjectProgressResponse;
import com.studyplanner.model.Chapter;
import com.studyplanner.model.Subject;
import com.studyplanner.repository.ChapterRepository;
import com.studyplanner.repository.SubjectRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProgressCalculationService {
    
    private final ChapterRepository chapterRepository;
    private final SubjectRepository subjectRepository;
    
    public ProgressStatsResponse calculateProgress(Long studyPlanId) {
        List<Subject> subjects = subjectRepository.findByStudyPlanIdWithChapters(studyPlanId);
        
        int totalChapters = 0;
        int completedChapters = 0;
        double totalHours = 0.0;
        double completedHours = 0.0;
        
        List<SubjectProgressResponse> subjectProgressList = subjects.stream()
                .map(subject -> {
                    List<Chapter> chapters = subject.getChapters();
                    int subjectTotal = chapters.size();
                    long subjectCompleted = chapters.stream()
                            .filter(c -> "COMPLETED".equals(c.getStatus()))
                            .count();
                    
                    double subjectTotalHours = chapters.stream()
                            .mapToDouble(Chapter::getEstimatedHours)
                            .sum();
                    
                    double subjectCompletedHours = chapters.stream()
                            .filter(c -> "COMPLETED".equals(c.getStatus()))
                            .mapToDouble(Chapter::getEstimatedHours)
                            .sum();
                    
                    double progressPercentage = subjectTotal > 0 
                            ? (subjectCompleted * 100.0 / subjectTotal) 
                            : 0.0;
                    
                    SubjectProgressResponse spr = new SubjectProgressResponse();
                    spr.setSubjectId(subject.getId());
                    spr.setSubjectName(subject.getName());
                    spr.setTotalChapters(subjectTotal);
                    spr.setCompletedChapters((int) subjectCompleted);
                    spr.setProgressPercentage(progressPercentage);
                    
                    return spr;
                })
                .collect(Collectors.toList());
        
        // Calculate overall stats
        for (Subject subject : subjects) {
            List<Chapter> chapters = subject.getChapters();
            totalChapters += chapters.size();
            completedChapters += (int) chapters.stream()
                    .filter(c -> "COMPLETED".equals(c.getStatus()))
                    .count();
            
            totalHours += chapters.stream()
                    .mapToDouble(Chapter::getEstimatedHours)
                    .sum();
            
            completedHours += chapters.stream()
                    .filter(c -> "COMPLETED".equals(c.getStatus()))
                    .mapToDouble(Chapter::getEstimatedHours)
                    .sum();
        }
        
        double overallProgress = totalChapters > 0 
                ? (completedChapters * 100.0 / totalChapters) 
                : 0.0;
        
        ProgressStatsResponse response = new ProgressStatsResponse();
        response.setOverallProgress(overallProgress);
        response.setTotalChapters(totalChapters);
        response.setCompletedChapters(completedChapters);
        response.setRemainingChapters(totalChapters - completedChapters);
        response.setTotalHours(totalHours);
        response.setCompletedHours(completedHours);
        response.setRemainingHours(totalHours - completedHours);
        response.setSubjectProgress(subjectProgressList);
        
        return response;
    }
}

