package com.studyplanner.dto;

import lombok.Data;

@Data
public class ToggleProgressRequest {
    private Long userId;
    private Long topicId;

    // Explicit Getters and Setters
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public Long getTopicId() { return topicId; }
    public void setTopicId(Long topicId) { this.topicId = topicId; }
}
