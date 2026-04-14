package com.studyplanner.repository;

import com.studyplanner.model.ManualStudyTask;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface ManualStudyTaskRepository extends JpaRepository<ManualStudyTask, Long> {
    List<ManualStudyTask> findByUserIdOrderByDateAsc(Long userId);
    List<ManualStudyTask> findByUserIdAndDate(Long userId, LocalDate date);
}
