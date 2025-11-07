package com.studyplanner.repository;

import com.studyplanner.model.Chapter;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ChapterRepository extends JpaRepository<Chapter, Long> {
    List<Chapter> findBySubjectId(Long subjectId);
    
    @Query("SELECT c FROM Chapter c WHERE c.subject.id = :subjectId AND c.status = :status")
    List<Chapter> findBySubjectIdAndStatus(@Param("subjectId") Long subjectId, @Param("status") String status);
    
    @Query("SELECT COUNT(c) FROM Chapter c WHERE c.subject.id = :subjectId AND c.status = 'COMPLETED'")
    Long countCompletedBySubjectId(@Param("subjectId") Long subjectId);
}

