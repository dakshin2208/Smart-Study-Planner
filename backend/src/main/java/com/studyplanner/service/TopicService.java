package com.studyplanner.service;

import com.studyplanner.dto.ToggleProgressRequest;
import com.studyplanner.dto.TopicProgressSummaryResponse;
import com.studyplanner.dto.TopicResponse;
import com.studyplanner.model.*;
import com.studyplanner.repository.TopicRepository;
import com.studyplanner.repository.UserRepository;
import com.studyplanner.repository.UserTopicProgressRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TopicService {

    private final TopicRepository topicRepository;
    private final UserTopicProgressRepository progressRepository;
    private final UserRepository userRepository;

    public List<TopicResponse> getTopicsBySubject(Long userId, SubjectType subjectType) {
        List<Topic> topics = topicRepository.findBySubjectType(subjectType);
        List<UserTopicProgress> userProgress = progressRepository.findByUserIdAndSubjectType(userId, subjectType);
        
        Map<Long, Boolean> completionMap = userProgress.stream()
                .collect(Collectors.toMap(p -> p.getTopic().getId(), UserTopicProgress::isCompleted));

        return topics.stream().map(t -> {
            TopicResponse response = new TopicResponse();
            response.setId(t.getId());
            response.setName(t.getName());
            response.setDifficulty(t.getDifficulty());
            response.setSubjectType(t.getSubjectType());
            response.setCompleted(completionMap.getOrDefault(t.getId(), false));
            return response;
        }).collect(Collectors.toList());
    }

    @Transactional
    public void toggleProgress(ToggleProgressRequest request) {
        UserTopicProgress progress = progressRepository
                .findByUserIdAndTopicId(request.getUserId(), request.getTopicId())
                .orElseGet(() -> {
                    UserTopicProgress newProgress = new UserTopicProgress();
                    newProgress.setUser(userRepository.findById(request.getUserId())
                            .orElseThrow(() -> new RuntimeException("User not found")));
                    newProgress.setTopic(topicRepository.findById(request.getTopicId())
                            .orElseThrow(() -> new RuntimeException("Topic not found")));
                    return newProgress;
                });

        progress.setCompleted(!progress.isCompleted());
        progress.setCompletedDate(progress.isCompleted() ? LocalDateTime.now() : null);
        progressRepository.save(progress);
    }

    public TopicProgressSummaryResponse getProgressSummary(Long userId, SubjectType subjectType) {
        long totalTopics = topicRepository.findBySubjectType(subjectType).size();
        long completedTopics = progressRepository.countCompletedByUserIdAndSubjectType(userId, subjectType);
        
        TopicProgressSummaryResponse response = new TopicProgressSummaryResponse();
        response.setTotalTopics(totalTopics);
        response.setCompletedTopics(completedTopics);
        response.setRemainingTopics(totalTopics - completedTopics);
        response.setPercentage(totalTopics > 0 ? (double) completedTopics / totalTopics * 100 : 0);
        
        return response;
    }
}
