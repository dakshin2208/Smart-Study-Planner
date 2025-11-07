package com.studyplanner.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "revision_schedules")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RevisionSchedule {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "chapter_id", nullable = false)
    private Chapter chapter;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
    
    @Column(name = "first_review_date", nullable = false)
    private LocalDate firstReviewDate;
    
    @Column(name = "next_review_date", nullable = false)
    private LocalDate nextReviewDate;
    
    @Column(name = "review_count")
    private Integer reviewCount = 0;
    
    @Column(name = "interval_days", nullable = false)
    private Integer intervalDays;
    
    @Column(name = "status")
    private String status = "PENDING";
    
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    @Column(name = "completed_at")
    private LocalDateTime completedAt;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}

