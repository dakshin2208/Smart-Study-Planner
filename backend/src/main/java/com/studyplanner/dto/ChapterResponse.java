package com.studyplanner.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ChapterResponse {
    private Long id;
    private String name;
    private Integer chapterNumber;
    private Double estimatedHours;
    private String status;
    private LocalDateTime completedAt;
}

