package com.studyplanner.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProgressStatsResponse {
    private Double overallProgress;
    private Integer totalChapters;
    private Integer completedChapters;
    private Integer remainingChapters;
    private Double totalHours;
    private Double completedHours;
    private Double remainingHours;
    private List<SubjectProgressResponse> subjectProgress;
}

