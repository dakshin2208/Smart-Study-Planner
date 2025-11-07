package com.studyplanner.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RevisionScheduleResponse {
    private Long id;
    private Long chapterId;
    private String chapterName;
    private String subjectName;
    private LocalDate nextReviewDate;
    private Integer reviewCount;
    private Integer intervalDays;
    private String status;
    private Boolean isOverdue;
}

