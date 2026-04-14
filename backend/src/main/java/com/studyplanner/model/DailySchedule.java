package com.studyplanner.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "daily_schedules",
       uniqueConstraints = @UniqueConstraint(columnNames = {"study_plan_id", "date", "chapter_id", "version"}))
@Data
@NoArgsConstructor
@AllArgsConstructor
public class DailySchedule {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "study_plan_id", nullable = false)
    private StudyPlan studyPlan;
    
    @Column(nullable = false)
    private LocalDate date;

    @Column(nullable = false)
    private Integer version = 1;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "subject_id", nullable = false)
    private Subject subject;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "chapter_id", nullable = false)
    private Chapter chapter;

    @Column(name = "scheduled_hours", nullable = false)
    private Double scheduledHours;

    @Column(name = "is_fallback")
    private Boolean isFallback = false;

    @Column(name = "status")
    private String status = "PENDING";
    
    @OneToMany(mappedBy = "dailySchedule", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<StudySession> studySessions = new ArrayList<>();

    // Explicit Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public StudyPlan getStudyPlan() { return studyPlan; }
    public void setStudyPlan(StudyPlan studyPlan) { this.studyPlan = studyPlan; }
    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }
    public Integer getVersion() { return version; }
    public void setVersion(Integer version) { this.version = version; }
    public Subject getSubject() { return subject; }
    public void setSubject(Subject subject) { this.subject = subject; }
    public Chapter getChapter() { return chapter; }
    public void setChapter(Chapter chapter) { this.chapter = chapter; }
    public Double getScheduledHours() { return scheduledHours; }
    public void setScheduledHours(Double scheduledHours) { this.scheduledHours = scheduledHours; }
    public Boolean getIsFallback() { return isFallback; }
    public void setIsFallback(Boolean isFallback) { this.isFallback = isFallback; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public List<StudySession> getStudySessions() { return studySessions; }
    public void setStudySessions(List<StudySession> studySessions) { this.studySessions = studySessions; }
}

