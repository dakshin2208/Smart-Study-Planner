package com.studyplanner.repository;

import com.studyplanner.model.DailySchedule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface DailyScheduleRepository extends JpaRepository<DailySchedule, Long> {
    List<DailySchedule> findByStudyPlanIdAndVersion(Long studyPlanId, Integer version);
    
    List<DailySchedule> findByStudyPlanIdAndDate(Long studyPlanId, LocalDate date);
    
    @Query("SELECT COALESCE(MAX(ds.version), 0) FROM DailySchedule ds WHERE ds.studyPlan.id = :studyPlanId")
    Integer findMaxVersionByStudyPlanId(@Param("studyPlanId") Long studyPlanId);

    List<DailySchedule> findByStudyPlanIdAndDateAndVersion(Long studyPlanId, LocalDate date, Integer version);

    void deleteByStudyPlanId(Long studyPlanId);

    List<DailySchedule> findByChapterId(Long chapterId);

    @Query("SELECT ds FROM DailySchedule ds JOIN FETCH ds.subject JOIN FETCH ds.chapter WHERE ds.studyPlan.id = :planId AND ds.date = :date")
    List<DailySchedule> findByStudyPlanIdAndDateWithDetails(@Param("planId") Long planId, @Param("date") LocalDate date);
}

