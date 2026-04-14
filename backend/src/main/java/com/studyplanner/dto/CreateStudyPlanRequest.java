package com.studyplanner.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateStudyPlanRequest {
    
    @NotNull(message = "User ID is required")
    private Long userId;
    
    @NotNull(message = "Exam date is required")
    @Future(message = "Exam date must be in the future")
    private LocalDate examDate;
    
    @NotNull(message = "Daily study hours is required")
    @Min(value = 1, message = "Daily study hours must be at least 1")
    @Max(value = 24, message = "Daily study hours cannot exceed 24")
    private Double dailyStudyHours;
    
    @NotEmpty(message = "At least one subject is required")
    private List<SubjectInput> subjects;
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SubjectInput {
        @NotBlank(message = "Subject name is required")
        private String name;
        
        @NotNull(message = "Total chapters is required")
        @Min(value = 1, message = "Total chapters must be at least 1")
        private Integer totalChapters;
        
        @NotNull(message = "Hours per chapter is required")
        @Min(value = 0, message = "Hours per chapter must be positive")
        private Double hoursPerChapter;

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public Integer getTotalChapters() { return totalChapters; }
        public void setTotalChapters(Integer totalChapters) { this.totalChapters = totalChapters; }
        public Double getHoursPerChapter() { return hoursPerChapter; }
        public void setHoursPerChapter(Double hoursPerChapter) { this.hoursPerChapter = hoursPerChapter; }
    }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public LocalDate getExamDate() { return examDate; }
    public void setExamDate(LocalDate examDate) { this.examDate = examDate; }
    public Double getDailyStudyHours() { return dailyStudyHours; }
    public void setDailyStudyHours(Double dailyStudyHours) { this.dailyStudyHours = dailyStudyHours; }
    public List<SubjectInput> getSubjects() { return subjects; }
    public void setSubjects(List<SubjectInput> subjects) { this.subjects = subjects; }
}

