package com.studyplanner.controller;

import com.studyplanner.dto.TopicResponse;
import com.studyplanner.dto.ai.InterviewDayPlan;
import com.studyplanner.dto.ai.PlanGenerateRequest;
import com.studyplanner.service.AIPlannerService;
import com.studyplanner.service.TopicService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/plan")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class PlanController {

    private final AIPlannerService aiPlannerService;
    private final TopicService topicService;

    @PostMapping("/generate")
    public ResponseEntity<List<InterviewDayPlan>> generatePlan(@RequestBody PlanGenerateRequest request) {
        // Fetch all topics for the subject (default user 1)
        List<TopicResponse> allTopics = topicService.getTopicsBySubject(1L, request.getSubject());
        
        // AIPlannerService already handles filtering and prioritization in the prompt,
        // but we pass only the relevant topics.
        return ResponseEntity.ok(aiPlannerService.generateInterviewPlan(allTopics, 7, 3.0));
    }
}
