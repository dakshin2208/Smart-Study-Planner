package com.studyplanner.dto.ai;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class InterviewDayPlan {
    private int day;
    private List<String> topics;

    // Explicit Getters and Setters
    public int getDay() { return day; }
    public void setDay(int day) { this.day = day; }
    public List<String> getTopics() { return topics; }
    public void setTopics(List<String> topics) { this.topics = topics; }
}
