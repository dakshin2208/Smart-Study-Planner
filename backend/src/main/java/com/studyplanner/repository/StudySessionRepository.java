package com.studyplanner.repository;

import com.studyplanner.model.StudySession;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface StudySessionRepository extends JpaRepository<StudySession, Long> {
    List<StudySession> findByDailyScheduleId(Long dailyScheduleId);
}

