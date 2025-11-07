package com.studyplanner.controller;

import com.studyplanner.dto.TimerSessionRequest;
import com.studyplanner.dto.TimerSessionResponse;
import com.studyplanner.service.TimerService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/timer")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:3000")
public class TimerController {
    
    private final TimerService timerService;
    
    @PostMapping("/start")
    public ResponseEntity<TimerSessionResponse> startTimer(@RequestBody TimerSessionRequest request) {
        TimerSessionResponse response = timerService.startTimer(request);
        return ResponseEntity.ok(response);
    }
    
    @PutMapping("/{id}/pause")
    public ResponseEntity<TimerSessionResponse> pauseTimer(@PathVariable Long id) {
        TimerSessionResponse response = timerService.pauseTimer(id);
        return ResponseEntity.ok(response);
    }
    
    @PutMapping("/{id}/resume")
    public ResponseEntity<TimerSessionResponse> resumeTimer(@PathVariable Long id) {
        TimerSessionResponse response = timerService.resumeTimer(id);
        return ResponseEntity.ok(response);
    }
    
    @PutMapping("/{id}/complete")
    public ResponseEntity<TimerSessionResponse> completeTimer(@PathVariable Long id) {
        TimerSessionResponse response = timerService.completeTimer(id);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/active")
    public ResponseEntity<TimerSessionResponse> getActiveTimer(@RequestParam Long planId) {
        TimerSessionResponse response = timerService.getActiveTimer(planId);
        if (response == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/sessions/{planId}")
    public ResponseEntity<List<TimerSessionResponse>> getTimerHistory(@PathVariable Long planId) {
        List<TimerSessionResponse> response = timerService.getTimerHistory(planId);
        return ResponseEntity.ok(response);
    }
}

