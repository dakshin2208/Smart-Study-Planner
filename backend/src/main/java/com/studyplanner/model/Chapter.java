package com.studyplanner.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "chapters", 
       uniqueConstraints = @UniqueConstraint(columnNames = {"subject_id", "chapter_number"}))
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Chapter {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "subject_id", nullable = false)
    private Subject subject;
    
    @Column(nullable = false)
    private String name;
    
    @Column(name = "chapter_number", nullable = false)
    private Integer chapterNumber;
    
    @Column(name = "estimated_hours", nullable = false)
    private Double estimatedHours;
    
    @Column(name = "status")
    private String status = "PENDING";
    
    @Column(name = "completed_at")
    private LocalDateTime completedAt;
}

