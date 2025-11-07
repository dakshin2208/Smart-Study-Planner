package com.studyplanner.controller;

import com.studyplanner.dto.*;
import com.studyplanner.service.*;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/study-plans")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:3000")
public class StudyPlanController {
    
    // Note: All endpoints require authentication via JWT token in Authorization header
    
    private final StudyPlanService studyPlanService;
    private final DashboardService dashboardService;
    private final ChapterService chapterService;
    private final ProgressCalculationService progressCalculationService;
    
    @PostMapping
    public ResponseEntity<StudyPlanResponse> createStudyPlan(
            @Valid @RequestBody CreateStudyPlanRequest request) {
        StudyPlanResponse response = studyPlanService.createStudyPlan(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<StudyPlanResponse> getStudyPlan(@PathVariable Long id) {
        StudyPlanResponse response = studyPlanService.getStudyPlan(id);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/{id}/dashboard")
    public ResponseEntity<DashboardResponse> getDashboard(
            @PathVariable Long id,
            @RequestParam(required = false) LocalDate date) {
        DashboardResponse response = dashboardService.getDashboard(id, date);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/{id}/progress")
    public ResponseEntity<ProgressStatsResponse> getProgress(@PathVariable Long id) {
        ProgressStatsResponse response = progressCalculationService.calculateProgress(id);
        return ResponseEntity.ok(response);
    }
    
    @PutMapping("/chapters/{id}/complete")
    public ResponseEntity<Void> markChapterComplete(@PathVariable Long id) {
        chapterService.markChapterAsComplete(id);
        return ResponseEntity.ok().build();
    }
    
    @GetMapping("/{id}/countdown")
    public ResponseEntity<com.studyplanner.dto.CountdownResponse> getCountdown(@PathVariable Long id) {
        com.studyplanner.dto.ProgressStatsResponse progress = progressCalculationService.calculateProgress(id);
        com.studyplanner.dto.CountdownResponse countdown = dashboardService.getCountdown(id, progress);
        return ResponseEntity.ok(countdown);
    }
}

