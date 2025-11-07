package com.studyplanner.controller;

import com.studyplanner.dto.StatisticsResponse;
import com.studyplanner.service.StatisticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/statistics")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:3000")
public class StatisticsController {
    
    private final StatisticsService statisticsService;
    
    @GetMapping("/{planId}")
    public ResponseEntity<StatisticsResponse> getStatistics(@PathVariable Long planId) {
        StatisticsResponse response = statisticsService.getStatistics(planId);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/{planId}/daily")
    public ResponseEntity<StatisticsResponse> getDailyStatistics(@PathVariable Long planId) {
        StatisticsResponse response = statisticsService.getStatistics(planId);
        // Filter to only return daily statistics
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/{planId}/weekly")
    public ResponseEntity<StatisticsResponse> getWeeklyStatistics(@PathVariable Long planId) {
        StatisticsResponse response = statisticsService.getStatistics(planId);
        // Filter to only return weekly statistics
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/{planId}/monthly")
    public ResponseEntity<StatisticsResponse> getMonthlyStatistics(@PathVariable Long planId) {
        StatisticsResponse response = statisticsService.getStatistics(planId);
        // Filter to only return monthly statistics
        return ResponseEntity.ok(response);
    }
}

