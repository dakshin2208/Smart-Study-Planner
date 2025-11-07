package com.studyplanner.controller;

import com.studyplanner.dto.RevisionScheduleResponse;
import com.studyplanner.service.RevisionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/revisions")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:3000")
public class RevisionController {
    
    private final RevisionService revisionService;
    
    @PostMapping("/schedule/{chapterId}")
    public ResponseEntity<RevisionScheduleResponse> scheduleRevision(
            @PathVariable Long chapterId,
            @RequestParam Long userId) {
        RevisionScheduleResponse response = revisionService.scheduleRevision(chapterId, userId);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/pending/{planId}")
    public ResponseEntity<List<RevisionScheduleResponse>> getPendingRevisions(@PathVariable Long planId) {
        List<RevisionScheduleResponse> response = revisionService.getPendingRevisions(planId);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/upcoming/{planId}")
    public ResponseEntity<List<RevisionScheduleResponse>> getUpcomingRevisions(@PathVariable Long planId) {
        List<RevisionScheduleResponse> response = revisionService.getUpcomingRevisions(planId);
        return ResponseEntity.ok(response);
    }
    
    @PutMapping("/{id}/complete")
    public ResponseEntity<Void> completeRevision(@PathVariable Long id) {
        revisionService.completeRevision(id);
        return ResponseEntity.ok().build();
    }
}

