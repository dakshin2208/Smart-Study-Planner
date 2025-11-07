package com.studyplanner.service;

import com.studyplanner.dto.RevisionScheduleResponse;
import com.studyplanner.model.Chapter;
import com.studyplanner.model.RevisionSchedule;
import com.studyplanner.model.User;
import com.studyplanner.repository.ChapterRepository;
import com.studyplanner.repository.RevisionScheduleRepository;
import com.studyplanner.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RevisionService {
    
    private final RevisionScheduleRepository revisionScheduleRepository;
    private final ChapterRepository chapterRepository;
    private final UserRepository userRepository;
    
    @Transactional
    public RevisionScheduleResponse scheduleRevision(Long chapterId, Long userId) {
        Chapter chapter = chapterRepository.findById(chapterId)
                .orElseThrow(() -> new RuntimeException("Chapter not found"));
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        // Check if revision already scheduled
        List<RevisionSchedule> existing = revisionScheduleRepository
                .findPendingByChapterIdAndUserId(chapterId, userId);
        if (!existing.isEmpty()) {
            return mapToResponse(existing.get(0));
        }
        
        LocalDate today = LocalDate.now();
        LocalDate firstReviewDate = today.plusDays(1);
        
        RevisionSchedule revision = new RevisionSchedule();
        revision.setChapter(chapter);
        revision.setUser(user);
        revision.setFirstReviewDate(firstReviewDate);
        revision.setNextReviewDate(firstReviewDate);
        revision.setReviewCount(0);
        revision.setIntervalDays(1);
        revision.setStatus("PENDING");
        
        revision = revisionScheduleRepository.save(revision);
        return mapToResponse(revision);
    }
    
    @Transactional
    public void completeRevision(Long revisionId) {
        RevisionSchedule revision = revisionScheduleRepository.findById(revisionId)
                .orElseThrow(() -> new RuntimeException("Revision schedule not found"));
        
        revision.setStatus("COMPLETED");
        revision.setCompletedAt(java.time.LocalDateTime.now());
        revision.setReviewCount(revision.getReviewCount() + 1);
        
        // Schedule next revision based on spaced repetition algorithm
        int reviewCount = revision.getReviewCount();
        int nextInterval;
        
        if (reviewCount == 1) {
            nextInterval = 3; // 3 days after first review
        } else if (reviewCount == 2) {
            nextInterval = 7; // 7 days after second review
        } else if (reviewCount == 3) {
            nextInterval = 14; // 14 days after third review
        } else if (reviewCount == 4) {
            nextInterval = 30; // 30 days after fourth review
        } else {
            // All reviews completed
            revisionScheduleRepository.save(revision);
            return;
        }
        
        // Create next revision schedule
        RevisionSchedule nextRevision = new RevisionSchedule();
        nextRevision.setChapter(revision.getChapter());
        nextRevision.setUser(revision.getUser());
        nextRevision.setFirstReviewDate(revision.getFirstReviewDate());
        nextRevision.setNextReviewDate(LocalDate.now().plusDays(nextInterval));
        nextRevision.setReviewCount(revisionCount);
        nextRevision.setIntervalDays(nextInterval);
        nextRevision.setStatus("PENDING");
        
        revisionScheduleRepository.save(revision);
        revisionScheduleRepository.save(nextRevision);
    }
    
    public List<RevisionScheduleResponse> getPendingRevisions(Long planId) {
        LocalDate today = LocalDate.now();
        return revisionScheduleRepository.findPendingRevisionsByPlanId(planId, today).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }
    
    public List<RevisionScheduleResponse> getUpcomingRevisions(Long planId) {
        return revisionScheduleRepository.findUpcomingRevisionsByPlanId(planId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }
    
    private RevisionScheduleResponse mapToResponse(RevisionSchedule revision) {
        RevisionScheduleResponse response = new RevisionScheduleResponse();
        response.setId(revision.getId());
        response.setChapterId(revision.getChapter().getId());
        response.setChapterName(revision.getChapter().getName());
        response.setSubjectName(revision.getChapter().getSubject().getName());
        response.setNextReviewDate(revision.getNextReviewDate());
        response.setReviewCount(revision.getReviewCount());
        response.setIntervalDays(revision.getIntervalDays());
        response.setStatus(revision.getStatus());
        response.setIsOverdue(revision.getNextReviewDate().isBefore(LocalDate.now()));
        return response;
    }
}

