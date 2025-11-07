package com.studyplanner.repository;

import com.studyplanner.model.RevisionSchedule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface RevisionScheduleRepository extends JpaRepository<RevisionSchedule, Long> {
    
    List<RevisionSchedule> findByChapterId(Long chapterId);
    
    @Query("SELECT r FROM RevisionSchedule r WHERE r.user.id = :userId AND r.status = 'PENDING' AND r.nextReviewDate <= :date ORDER BY r.nextReviewDate ASC")
    List<RevisionSchedule> findPendingRevisionsByUserId(@Param("userId") Long userId, @Param("date") LocalDate date);
    
    @Query("SELECT r FROM RevisionSchedule r WHERE r.chapter.subject.studyPlan.id = :planId AND r.status = 'PENDING' AND r.nextReviewDate <= :date ORDER BY r.nextReviewDate ASC")
    List<RevisionSchedule> findPendingRevisionsByPlanId(@Param("planId") Long planId, @Param("date") LocalDate date);
    
    @Query("SELECT r FROM RevisionSchedule r WHERE r.chapter.subject.studyPlan.id = :planId AND r.status = 'PENDING' ORDER BY r.nextReviewDate ASC")
    List<RevisionSchedule> findUpcomingRevisionsByPlanId(@Param("planId") Long planId);
    
    @Query("SELECT r FROM RevisionSchedule r WHERE r.chapter.id = :chapterId AND r.user.id = :userId AND r.status = 'PENDING'")
    List<RevisionSchedule> findPendingByChapterIdAndUserId(@Param("chapterId") Long chapterId, @Param("userId") Long userId);
}

