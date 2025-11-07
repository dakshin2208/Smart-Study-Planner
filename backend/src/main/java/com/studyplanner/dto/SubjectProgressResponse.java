package com.studyplanner.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SubjectProgressResponse {
    private Long subjectId;
    private String subjectName;
    private Integer totalChapters;
    private Integer completedChapters;
    private Double progressPercentage;
}

