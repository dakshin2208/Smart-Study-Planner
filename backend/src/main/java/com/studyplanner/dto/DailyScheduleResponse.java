package com.studyplanner.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DailyScheduleResponse {
    private Long id;
    private LocalDate date;
    private String subjectName;
    private String chapterName;
    private Integer chapterNumber;
    private Double scheduledHours;
    private String status;
    private Long chapterId;
}

