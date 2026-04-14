package com.studyplanner.dto;

import lombok.Data;
import java.util.List;

@Data
public class CreateSubjectRequest {
    private Long studyPlanId;
    private String name;
    private java.time.LocalDate examDate;
    private Integer difficultyLevel;
    private List<ChapterInput> chapters;

    @Data
    public static class ChapterInput {
        private String name;
        private double estimatedHours;
        private int order;

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public double getEstimatedHours() { return estimatedHours; }
        public void setEstimatedHours(double estimatedHours) { this.estimatedHours = estimatedHours; }
        public int getOrder() { return order; }
        public void setOrder(int order) { this.order = order; }
    }

    public Long getStudyPlanId() { return studyPlanId; }
    public void setStudyPlanId(Long studyPlanId) { this.studyPlanId = studyPlanId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public java.time.LocalDate getExamDate() { return examDate; }
    public void setExamDate(java.time.LocalDate examDate) { this.examDate = examDate; }
    public Integer getDifficultyLevel() { return difficultyLevel; }
    public void setDifficultyLevel(Integer difficultyLevel) { this.difficultyLevel = difficultyLevel; }
    public List<ChapterInput> getChapters() { return chapters; }
    public void setChapters(List<ChapterInput> chapters) { this.chapters = chapters; }
}
