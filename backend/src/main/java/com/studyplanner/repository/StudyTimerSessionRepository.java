package com.studyplanner.repository;

import com.studyplanner.model.StudyTimerSession;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface StudyTimerSessionRepository extends JpaRepository<StudyTimerSession, Long> {
    
    Optional<StudyTimerSession> findByStatusAndDailyScheduleId(String status, Long dailyScheduleId);
    
    @Query("SELECT t FROM StudyTimerSession t WHERE t.status = 'ACTIVE' AND t.dailySchedule.studyPlan.id = :planId")
    Optional<StudyTimerSession> findActiveByPlanId(@Param("planId") Long planId);
    
    @Query("SELECT t FROM StudyTimerSession t WHERE t.dailySchedule.studyPlan.id = :planId ORDER BY t.createdAt DESC")
    List<StudyTimerSession> findByPlanId(@Param("planId") Long planId);
    
    List<StudyTimerSession> findByDailyScheduleIdOrderByCreatedAtDesc(Long dailyScheduleId);
}

