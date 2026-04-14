package com.studyplanner.repository;

import com.studyplanner.model.SubjectType;
import com.studyplanner.model.UserTopicProgress;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserTopicProgressRepository extends JpaRepository<UserTopicProgress, Long> {
    
    Optional<UserTopicProgress> findByUserIdAndTopicId(Long userId, Long topicId);
    
    @Query("SELECT utp FROM UserTopicProgress utp JOIN utp.topic t " +
           "WHERE utp.user.id = :userId AND t.subjectType = :subjectType")
    List<UserTopicProgress> findByUserIdAndSubjectType(@Param("userId") Long userId, 
                                                       @Param("subjectType") SubjectType subjectType);
    
    @Query("SELECT COUNT(utp) FROM UserTopicProgress utp JOIN utp.topic t " +
           "WHERE utp.user.id = :userId AND t.subjectType = :subjectType AND utp.completed = true")
    long countCompletedByUserIdAndSubjectType(@Param("userId") Long userId, 
                                               @Param("subjectType") SubjectType subjectType);
}
