package com.studyplanner.repository;

import com.studyplanner.model.StudyPlan;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface StudyPlanRepository extends JpaRepository<StudyPlan, Long> {
    List<StudyPlan> findByUserId(Long userId);
    
    @Query("SELECT sp FROM StudyPlan sp LEFT JOIN FETCH sp.subjects WHERE sp.id = :id")
    Optional<StudyPlan> findByIdWithSubjects(@Param("id") Long id);
}

