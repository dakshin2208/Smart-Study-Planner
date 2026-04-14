package com.studyplanner.dto.ai;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SubjectSuggestionDTO {
    private String subjectName;
    private List<SuggestedChapterDTO> chapters;
    private double totalEstimatedHours;
    private String recommendedDifficulty; // Easy, Medium, Hard

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SuggestedChapterDTO {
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

    public String getSubjectName() { return subjectName; }
    public void setSubjectName(String subjectName) { this.subjectName = subjectName; }
    public List<SuggestedChapterDTO> getChapters() { return chapters; }
    public void setChapters(List<SuggestedChapterDTO> chapters) { this.chapters = chapters; }
    public double getTotalEstimatedHours() { return totalEstimatedHours; }
    public void setTotalEstimatedHours(double totalEstimatedHours) { this.totalEstimatedHours = totalEstimatedHours; }
    public String getRecommendedDifficulty() { return recommendedDifficulty; }
    public void setRecommendedDifficulty(String recommendedDifficulty) { this.recommendedDifficulty = recommendedDifficulty; }
}
