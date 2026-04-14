package com.studyplanner.dto.ai;

import lombok.Data;
import java.util.List;

@Data
public class SubjectDTO {
    private String name;
    private String examDate;
    private List<ChapterDTO> chapters;
}
