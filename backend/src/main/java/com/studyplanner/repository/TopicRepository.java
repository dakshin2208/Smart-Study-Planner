package com.studyplanner.repository;

import com.studyplanner.model.SubjectType;
import com.studyplanner.model.Topic;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TopicRepository extends JpaRepository<Topic, Long> {
    List<Topic> findBySubjectType(SubjectType subjectType);
}
