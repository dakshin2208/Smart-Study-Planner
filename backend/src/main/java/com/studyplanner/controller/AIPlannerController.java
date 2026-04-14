package com.studyplanner.controller;

import com.studyplanner.dto.TopicResponse;
import com.studyplanner.dto.ai.InterviewPlanRequest;
import com.studyplanner.dto.ai.StudyPlanResponseDTO;
import com.studyplanner.dto.ai.SubjectSuggestionDTO;
import com.studyplanner.service.AIPlannerService;
import com.studyplanner.service.TopicService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/ai-planner")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class AIPlannerController {

    private final AIPlannerService aiPlannerService;
    private final TopicService topicService;

    @GetMapping("/suggest")
    public ResponseEntity<SubjectSuggestionDTO> suggestSubject(@RequestParam String subjectName) {
        return ResponseEntity.ok(aiPlannerService.suggestSubjectStructure(subjectName));
    }
}
