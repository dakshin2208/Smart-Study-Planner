package com.studyplanner.controller;

import com.studyplanner.model.ManualStudyTask;
import com.studyplanner.service.ManualStudyTaskService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/manual-tasks")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class ManualTaskController {

    private final ManualStudyTaskService manualStudyTaskService;

    @PostMapping
    public ResponseEntity<ManualStudyTask> createTask(@RequestBody ManualStudyTask task) {
        // Force userId to 1 for now if not provided
        if (task.getUserId() == null) task.setUserId(1L);
        return ResponseEntity.ok(manualStudyTaskService.createTask(task));
    }

    @GetMapping("/{userId}")
    public ResponseEntity<List<ManualStudyTask>> getTasksByUser(@PathVariable Long userId) {
        return ResponseEntity.ok(manualStudyTaskService.getTasksByUser(userId));
    }

    @PostMapping("/{taskId}/toggle")
    public ResponseEntity<Void> toggleTask(@PathVariable Long taskId) {
        manualStudyTaskService.toggleTask(taskId);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{taskId}")
    public ResponseEntity<Void> deleteTask(@PathVariable Long taskId) {
        manualStudyTaskService.deleteTask(taskId);
        return ResponseEntity.ok().build();
    }
}
