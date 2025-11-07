package com.studyplanner.repository;

import com.studyplanner.model.StudyStatistics;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface StudyStatisticsRepository extends JpaRepository<StudyStatistics, Long> {
    
    Optional<StudyStatistics> findByUserIdAndStudyPlanIdAndDate(Long userId, Long studyPlanId, LocalDate date);
    
    @Query("SELECT s FROM StudyStatistics s WHERE s.user.id = :userId AND s.studyPlan.id = :planId AND s.date >= :startDate AND s.date <= :endDate ORDER BY s.date ASC")
    List<StudyStatistics> findByUserIdAndPlanIdAndDateRange(@Param("userId") Long userId, @Param("planId") Long planId, @Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);
    
    @Query("SELECT s FROM StudyStatistics s WHERE s.studyPlan.id = :planId ORDER BY s.date DESC")
    List<StudyStatistics> findByStudyPlanId(@Param("planId") Long planId);
    
    @Query("SELECT SUM(s.hoursStudied) FROM StudyStatistics s WHERE s.studyPlan.id = :planId")
    Double getTotalHoursByPlanId(@Param("planId") Long planId);
    
    @Query("SELECT AVG(s.hoursStudied) FROM StudyStatistics s WHERE s.studyPlan.id = :planId AND s.date >= :startDate")
    Double getAverageHoursByPlanId(@Param("planId") Long planId, @Param("startDate") LocalDate startDate);
    
    @Query("SELECT SUM(s.chaptersCompleted) FROM StudyStatistics s WHERE s.studyPlan.id = :planId")
    Integer getTotalChaptersCompletedByPlanId(@Param("planId") Long planId);
    
    @Query("SELECT SUM(s.sessionsCount) FROM StudyStatistics s WHERE s.studyPlan.id = :planId")
    Integer getTotalSessionsByPlanId(@Param("planId") Long planId);
}

