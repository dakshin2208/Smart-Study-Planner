package com.studyplanner.repository;

import com.studyplanner.model.StudyStreak;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface StudyStreakRepository extends JpaRepository<StudyStreak, Long> {
    
    Optional<StudyStreak> findByUserIdAndStudyPlanId(Long userId, Long studyPlanId);
    
    @Query("SELECT s FROM StudyStreak s WHERE s.user.id = :userId")
    List<StudyStreak> findByUserId(@Param("userId") Long userId);
    
    @Query("SELECT s FROM StudyStreak s WHERE s.studyPlan.id = :planId")
    List<StudyStreak> findByStudyPlanId(@Param("planId") Long planId);
}

