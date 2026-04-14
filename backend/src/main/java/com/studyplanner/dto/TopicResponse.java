package com.studyplanner.dto;

import com.studyplanner.model.Difficulty;
import com.studyplanner.model.SubjectType;
import lombok.Data;

@Data
public class TopicResponse {
    private Long id;
    private String name;
    private Difficulty difficulty;
    private SubjectType subjectType;
    private boolean completed;

    // Explicit Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public Difficulty getDifficulty() { return difficulty; }
    public void setDifficulty(Difficulty difficulty) { this.difficulty = difficulty; }
    public SubjectType getSubjectType() { return subjectType; }
    public void setSubjectType(SubjectType subjectType) { this.subjectType = subjectType; }
    public boolean isCompleted() { return completed; }
    public void setCompleted(boolean completed) { this.completed = completed; }
}
