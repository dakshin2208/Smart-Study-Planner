package com.studyplanner.dto.ai;

import com.studyplanner.model.SubjectType;
import lombok.Data;

@Data
public class InterviewPlanRequest {
    private Long userId;
    private SubjectType subjectType;
    private int availableDays;
    private double dailyHours;

    // Explicit Getters and Setters
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public SubjectType getSubjectType() { return subjectType; }
    public void setSubjectType(SubjectType subjectType) { this.subjectType = subjectType; }
    public int getAvailableDays() { return availableDays; }
    public void setAvailableDays(int availableDays) { this.availableDays = availableDays; }
    public double getDailyHours() { return dailyHours; }
    public void setDailyHours(double dailyHours) { this.dailyHours = dailyHours; }
}
