package com.studyplanner.service;

import com.studyplanner.model.ManualStudyTask;
import com.studyplanner.repository.ManualStudyTaskRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ManualStudyTaskService {

    private final ManualStudyTaskRepository manualStudyTaskRepository;

    public ManualStudyTask createTask(ManualStudyTask task) {
        return manualStudyTaskRepository.save(task);
    }

    public List<ManualStudyTask> getTasksByUser(Long userId) {
        return manualStudyTaskRepository.findByUserIdOrderByDateAsc(userId);
    }

    public List<ManualStudyTask> getTodayTasks(Long userId) {
        return manualStudyTaskRepository.findByUserIdAndDate(userId, LocalDate.now());
    }

    public void toggleTask(Long taskId) {
        ManualStudyTask task = manualStudyTaskRepository.findById(taskId)
                .orElseThrow(() -> new RuntimeException("Task not found"));
        task.setCompleted(!task.isCompleted());
        manualStudyTaskRepository.save(task);
    }

    public void deleteTask(Long taskId) {
        manualStudyTaskRepository.deleteById(taskId);
    }
}
