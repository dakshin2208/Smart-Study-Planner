package com.studyplanner.controller;

import com.studyplanner.dto.*;
import com.studyplanner.dto.ai.StudyPlanResponseDTO;
import com.studyplanner.model.StudyPlan;
import com.studyplanner.repository.StudyPlanRepository;
import com.studyplanner.service.*;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.studyplanner.model.DailySchedule;
import com.studyplanner.repository.DailyScheduleRepository;
import lombok.extern.slf4j.Slf4j;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/study-plans")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:3000")
@Slf4j
public class StudyPlanController {
    
    private final ProgressCalculationService progressCalculationService;
    private final AIPlannerService aiPlannerService;
    private final RuleEngineService ruleEngineService;
    private final StudyPlanRepository studyPlanRepository;
    private final StudyPlanService studyPlanService;
    private final DashboardService dashboardService;
    private final ChapterService chapterService;
    private final DailyScheduleRepository dailyScheduleRepository;
    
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

    @PostMapping("/{id}/generate-ai-plan")
    public ResponseEntity<Void> generateAiPlan(@PathVariable Long id) {
        try {
            aiPlannerService.generateAIPlan(id);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            log.error("AI generation endpoint failed for ID: {}", id, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/{id}/latest-plan")
    public ResponseEntity<List<DailySchedule>> getLatestPlan(@PathVariable Long id) {
        Integer currentVersion = dailyScheduleRepository.findMaxVersionByStudyPlanId(id);
        if (currentVersion == null || currentVersion == 0) {
            return ResponseEntity.ok(java.util.Collections.emptyList());
        }
        List<DailySchedule> schedules = dailyScheduleRepository.findByStudyPlanIdAndVersion(id, currentVersion);
        return ResponseEntity.ok(schedules);
    }
}

