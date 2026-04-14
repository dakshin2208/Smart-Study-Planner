package com.studyplanner.controller;

import com.studyplanner.dto.CreateSubjectRequest;
import com.studyplanner.dto.SubjectResponse;
import com.studyplanner.service.StudyPlanService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/subjects")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:3000")
public class SubjectController {

    private final StudyPlanService studyPlanService;

    @PostMapping
    public ResponseEntity<SubjectResponse> addSubject(@RequestBody CreateSubjectRequest request) {
        return ResponseEntity.ok(studyPlanService.addSubject(request));
    }
}
