package com.studyplanner.repository;

import com.studyplanner.model.Subject;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SubjectRepository extends JpaRepository<Subject, Long> {
    List<Subject> findByStudyPlanId(Long studyPlanId);
    
    @Query("SELECT s FROM Subject s LEFT JOIN FETCH s.chapters WHERE s.studyPlan.id = :studyPlanId")
    List<Subject> findByStudyPlanIdWithChapters(@Param("studyPlanId") Long studyPlanId);
}

