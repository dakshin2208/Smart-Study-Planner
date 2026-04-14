package com.studyplanner.dto.ai;

import com.studyplanner.model.SubjectType;
import lombok.Data;

@Data
public class PlanGenerateRequest {
    private SubjectType subject;

    // Explicit Getters and Setters
    public SubjectType getSubject() { return subject; }
    public void setSubject(SubjectType subject) { this.subject = subject; }
}
