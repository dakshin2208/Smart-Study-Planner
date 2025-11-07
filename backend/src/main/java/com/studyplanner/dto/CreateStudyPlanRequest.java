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
    }
}

