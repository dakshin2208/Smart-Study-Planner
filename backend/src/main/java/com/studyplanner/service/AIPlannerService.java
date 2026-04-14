package com.studyplanner.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.studyplanner.dto.TopicResponse;
import com.studyplanner.dto.ai.*;
import java.util.Collections;
import com.fasterxml.jackson.core.type.TypeReference;
import com.studyplanner.model.Chapter;
import com.studyplanner.model.StudyPlan;
import com.studyplanner.model.Subject;
import com.studyplanner.repository.StudyPlanRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.web.client.HttpClientErrorException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
@RequiredArgsConstructor
public class AIPlannerService {

    private static final Logger log = LoggerFactory.getLogger(AIPlannerService.class);

    private final StudyPlanRepository studyPlanRepository;
    private final RuleEngineService ruleEngineService;
    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    @Value("${gemini.api.key}")
    private String apiKey;

    @Value("${gemini.api.url}")
    private String apiUrl;

    public SubjectSuggestionDTO suggestSubjectStructure(String subjectName) {
        log.info("Requesting AI suggestion for subject: {}", subjectName);
        String prompt = "Suggest a study structure for the subject: '" + subjectName + "'.\n" +
                "Think like an expert educator.\n" +
                "Requirements:\n" +
                "1. Break down the subject into 4-8 logical chapters/topics.\n" +
                "2. Predict study hours for each chapter (realistic for a student).\n" +
                "3. Recommend an overall difficulty level (Easy, Medium, Hard).\n\n" +
                "Output STRICT JSON only (no markdown, no preamble):\n" +
                "{\n" +
                "  \"subjectName\": \"" + subjectName + "\",\n" +
                "  \"recommendedDifficulty\": \"Medium\",\n" +
                "  \"chapters\": [\n" +
                "    { \"name\": \"Introduction\", \"estimatedHours\": 2.0, \"order\": 1 }\n" +
                "  ],\n" +
                "  \"totalEstimatedHours\": 15.0\n" +
                "}\n";

        try {
            String jsonResponse = callGeminiWithRetry(prompt).getDailyPlan() != null ? 
                    callGeminiAPI(prompt) : ""; // Reuse raw API call for different schema
            
            // For suggestion, we need a different parsing logic since the schema differs from StudyPlanResponseDTO
            return objectMapper.readValue(jsonResponse, SubjectSuggestionDTO.class);
        } catch (Exception e) {
            log.error("Failed to get AI suggestion for {}: {}", subjectName, e.getMessage());
            throw new RuntimeException("AI brainstorming failed. Try adding manually.");
        }
    }

    public void generateAIPlan(Long studyPlanId) {
        StudyPlan studyPlan = studyPlanRepository.findByIdWithSubjects(studyPlanId)
                .orElseThrow(() -> new RuntimeException("Study plan not found"));

        log.info("Starting AI plan generation for study plan ID: {}", studyPlanId);
        String prompt = buildPrompt(studyPlan);
        
        try {
            StudyPlanResponseDTO aiResponse = callGeminiWithRetry(prompt);
            validateAIResponse(aiResponse);
            ruleEngineService.validateAndSavePlan(studyPlan, aiResponse);
            log.info("AI plan successfully generated and saved for study plan ID: {}", studyPlanId);
        } catch (Exception e) {
            log.warn("AI generation failed for study plan ID: {}. Reason: {}. Triggering fallback.", studyPlanId, e.getMessage());
            int version = (studyPlan.getCurrentVersion() != null ? studyPlan.getCurrentVersion() : 0) + 1;
            studyPlan.setCurrentVersion(version);
            studyPlanRepository.save(studyPlan);
            ruleEngineService.generateFallbackPlan(studyPlan, version);
        }
    }

    private StudyPlanResponseDTO callGeminiWithRetry(String prompt) {
        int maxRetries = 3;
        int delayMs = 2500;
        Exception lastException = null;

        for (int i = 0; i < maxRetries; i++) {
            try {
                if (i > 0) {
                    log.info("Retrying Gemini API call (Attempt {}/{})...", i + 1, maxRetries);
                    Thread.sleep(delayMs);
                }
                String jsonResponse = callGeminiAPI(prompt);
                return parseAIResponse(jsonResponse);
            } catch (HttpClientErrorException.TooManyRequests e) {
                log.warn("Gemini API rate limit hit (429).");
                lastException = e;
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new RuntimeException("AI generation interrupted");
            } catch (Exception e) {
                log.error("Unexpected error during AI generation attempt " + (i + 1), e);
                lastException = e;
                if (!(e instanceof HttpClientErrorException)) break; // Only retry HTTP errors
            }
        }
        throw new RuntimeException("AI service unavailable after retries: " + 
                (lastException != null ? lastException.getMessage() : "Unknown error"));
    }

    private void validateAIResponse(StudyPlanResponseDTO response) {
        if (response == null || response.getDailyPlan() == null || response.getDailyPlan().isEmpty()) {
            throw new RuntimeException("AI response contains no study plan data");
        }
        
        boolean hasTasks = response.getDailyPlan().stream()
                .anyMatch(day -> day.getTasks() != null && !day.getTasks().isEmpty());
        
        if (!hasTasks) {
            throw new RuntimeException("AI response contains empty task lists");
        }

        // Check for invalid durations
        for (DailyPlanDTO day : response.getDailyPlan()) {
            for (TaskDTO task : day.getTasks()) {
                if (task.getDurationHours() <= 0) {
                    throw new RuntimeException("AI response contains tasks with invalid duration");
                }
            }
        }
    }

    private String buildPrompt(StudyPlan studyPlan) {
        StringBuilder sb = new StringBuilder();
        sb.append("You are an AI study planner.\n\n");
        sb.append("Input:\n");
        
        for (Subject subject : studyPlan.getSubjects()) {
            sb.append("- Subject: ").append(subject.getName());
            if (subject.getExamDate() != null) sb.append(" (Exam: ").append(subject.getExamDate()).append(")");
            sb.append("\n  Chapters:\n");
            for (Chapter chapter : subject.getChapters()) {
                sb.append("    * ").append(chapter.getName())
                  .append(" (Status: ").append(chapter.getStatus())
                  .append(", Hours: ").append(chapter.getEstimatedHours()).append(")\n");
            }
        }
        
        sb.append("- Overall Exam Date: ").append(studyPlan.getExamDate()).append("\n");
        sb.append("- Daily Available Hours: ").append(studyPlan.getDailyStudyHours()).append("\n\n");
        
        sb.append("Rules:\n");
        sb.append("- Only include incomplete chapters.\n");
        sb.append("- Distribution: Logical sequence of chapters per subject.\n");
        sb.append("- Prioritize subjects with earlier exam dates.\n");
        sb.append("- Daily Limit: Do not exceed ").append(studyPlan.getDailyStudyHours()).append(" total hours per day.\n");
        sb.append("- Date Range: From ").append(LocalDate.now()).append(" to ").append(studyPlan.getExamDate()).append(".\n");
        sb.append("- Format: YYYY-MM-DD.\n\n");
        
        sb.append("Output STRICT JSON only (no markdown, no preamble):\n");
        sb.append("{\n");
        sb.append("  \"dailyPlan\": [\n");
        sb.append("    {\n");
        sb.append("      \"date\": \"YYYY-MM-DD\",\n");
        sb.append("      \"tasks\": [\n");
        sb.append("        { \"subject\": \"Subject\", \"chapter\": \"Chapter\", \"durationHours\": 1.5 }\n");
        sb.append("      ]\n");
        sb.append("    }\n");
        sb.append("  ]\n");
        sb.append("}\n");
        
        return sb.toString();
    }

    private String callGeminiAPI(String prompt) {
        String url = apiUrl + "?key=" + apiKey;

        Map<String, Object> requestBody = new HashMap<>();
        List<Map<String, Object>> contents = new ArrayList<>();
        Map<String, Object> part = new HashMap<>();
        part.put("text", prompt);
        List<Map<String, Object>> parts = new ArrayList<>();
        parts.add(part);
        Map<String, Object> content = new HashMap<>();
        content.put("parts", parts);
        contents.add(content);
        requestBody.put("contents", contents);
        requestBody.put("model", "models/gemini-2.0-flash");

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);

        String response = restTemplate.postForObject(url, entity, String.class);
        return extractJsonFromGeminiResponse(response);
    }

    private String extractJsonFromGeminiResponse(String response) {
        try {
            JsonNode root = objectMapper.readTree(response);
            String text = root.path("candidates").get(0).path("content").path("parts").get(0).path("text").asText();
            
            // Clean markdown if present
            if (text.contains("```json")) {
                text = text.substring(text.indexOf("```json") + 7);
                text = text.substring(0, text.lastIndexOf("```"));
            } else if (text.contains("```")) {
                text = text.substring(text.indexOf("```") + 3);
                text = text.substring(0, text.lastIndexOf("```"));
            }
            return text.trim();
        } catch (Exception e) {
            log.error("Error extracting JSON from Gemini response", e);
            throw new RuntimeException("Invalid response from AI");
        }
    }

    private StudyPlanResponseDTO parseAIResponse(String jsonResponse) {
        try {
            return objectMapper.readValue(jsonResponse, StudyPlanResponseDTO.class);
        } catch (Exception e) {
            log.error("Error parsing AI JSON response", e);
            throw new RuntimeException("Failed to parse AI study plan");
        }
    }
    public List<InterviewDayPlan> generateInterviewPlan(List<TopicResponse> topics, int availableDays, double dailyHours) {
        log.info("Generating AI interview plan for {} topics over {} days", topics.size(), availableDays);
        String prompt = buildInterviewPrompt(topics, availableDays, dailyHours);
        
        try {
            String jsonResponse = callGeminiAPI(prompt);
            return objectMapper.readValue(jsonResponse, new TypeReference<List<InterviewDayPlan>>() {});
        } catch (Exception e) {
            log.error("Interview AI generation failed: {}", e.getMessage());
            return Collections.emptyList();
        }
    }

    private String buildInterviewPrompt(List<TopicResponse> topics, int availableDays, double dailyHours) {
        StringBuilder sb = new StringBuilder();
        sb.append("You are an AI technical interview coach.\n\n");
        sb.append("Task: Create a highly optimized study plan for interview preparation.\n\n");
        sb.append("Input Topics:\n");
        
        for (TopicResponse topic : topics) {
            sb.append("- ").append(topic.getName())
              .append(" (Difficulty: ").append(topic.getDifficulty())
              .append(", Status: ").append(topic.isCompleted() ? "Completed" : "Incomplete")
              .append(")\n");
        }
        
        sb.append("\nConstraint:\n");
        sb.append("- Available Days: ").append(availableDays).append("\n");
        sb.append("- Daily Study Hours: ").append(dailyHours).append("\n\n");
        
        sb.append("Rules:\n");
        sb.append("- Focus ONLY on Incomplete topics.\n");
        sb.append("- STRICT PRIORITY: Schedule HARD topics in the first few days while energy is high.\n");
        sb.append("- Balance the difficulty later including Medium then Easy.\n");
        sb.append("- Each day must not exceed ").append(dailyHours).append(" hours.\n");
        sb.append("- Predict realistic time required for each topic based on difficulty.\n");
        sb.append("- Format output as a day-wise schedule.\n\n");
        
        sb.append("Output STRICT JSON only (no markdown, no preamble):\n");
        sb.append("[\n");
        sb.append("  {\n");
        sb.append("    \"day\": 1,\n");
        sb.append("    \"topics\": [\"Topic Name 1\", \"Topic Name 2\"]\n");
        sb.append("  }\n");
        sb.append("]\n");
        
        return sb.toString();
    }
}
