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
    List<DailySchedule> findByStudyPlanId(Long studyPlanId);
    
    List<DailySchedule> findByStudyPlanIdAndDate(Long studyPlanId, LocalDate date);
    
    @Query("SELECT ds FROM DailySchedule ds LEFT JOIN FETCH ds.chapter LEFT JOIN FETCH ds.subject WHERE ds.studyPlan.id = :studyPlanId AND ds.date = :date")
    List<DailySchedule> findByStudyPlanIdAndDateWithDetails(@Param("studyPlanId") Long studyPlanId, @Param("date") LocalDate date);
    
    @Query("SELECT ds FROM DailySchedule ds LEFT JOIN FETCH ds.chapter WHERE ds.chapter.id = :chapterId")
    List<DailySchedule> findByChapterId(@Param("chapterId") Long chapterId);
}

