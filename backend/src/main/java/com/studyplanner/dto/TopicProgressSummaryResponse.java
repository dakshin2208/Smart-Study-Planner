package com.studyplanner.dto;

import lombok.Data;

@Data
public class TopicProgressSummaryResponse {
    private long totalTopics;
    private long completedTopics;
    private long remainingTopics;
    private double percentage;

    // Explicit Getters and Setters
    public long getTotalTopics() { return totalTopics; }
    public void setTotalTopics(long totalTopics) { this.totalTopics = totalTopics; }
    public long getCompletedTopics() { return completedTopics; }
    public void setCompletedTopics(long completedTopics) { this.completedTopics = completedTopics; }
    public long getRemainingTopics() { return remainingTopics; }
    public void setRemainingTopics(long remainingTopics) { this.remainingTopics = remainingTopics; }
    public double getPercentage() { return percentage; }
    public void setPercentage(double percentage) { this.percentage = percentage; }
}
