package com.studyplanner.dto.ai;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DailyPlanDTO {
    private String date;
    private List<TaskDTO> tasks;

    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }
    public List<TaskDTO> getTasks() { return tasks; }
    public void setTasks(List<TaskDTO> tasks) { this.tasks = tasks; }
}
