package com.studyplanner.controller;

import com.studyplanner.dto.ToggleProgressRequest;
import com.studyplanner.dto.TopicProgressSummaryResponse;
import com.studyplanner.dto.TopicResponse;
import com.studyplanner.model.SubjectType;
import com.studyplanner.service.TopicService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/topics")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class TopicController {

    private final TopicService topicService;

    @GetMapping("/{subjectType}")
    public ResponseEntity<?> getTopics(@PathVariable String subjectType) {
        try {
            SubjectType type = SubjectType.valueOf(subjectType.toUpperCase());
            return ResponseEntity.ok(topicService.getTopicsBySubject(1L, type));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body("Invalid subject type. Use DSA, DBMS, OS, CN, or SYSTEM_DESIGN");
        }
    }

    @PostMapping("/progress/toggle")
    public ResponseEntity<Void> toggleProgress(@RequestBody ToggleProgressRequest request) {
        topicService.toggleProgress(request);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/progress/{subjectType}")
    public ResponseEntity<?> getProgressSummary(@PathVariable String subjectType) {
        try {
            SubjectType type = SubjectType.valueOf(subjectType.toUpperCase());
            return ResponseEntity.ok(topicService.getProgressSummary(1L, type));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body("Invalid subject type");
        }
    }
}
