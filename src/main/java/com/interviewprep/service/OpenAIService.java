package com.interviewprep.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class OpenAIService {

    @Value("${openai.api.key}")
    private String apiKey;

    @Value("${openai.api.url}")
    private String apiUrl;

    @Value("${openai.model}")
    private String model;

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    // ── Simple single-turn completion ─────────────────────────
    public String complete(String systemPrompt, String userMessage) {
        return complete(systemPrompt, List.of(Map.of("role", "user", "content", userMessage)));
    }

    // ── Multi-turn conversation ───────────────────────────────
    public String complete(String systemPrompt, List<Map<String, String>> messages) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(apiKey);

        List<Map<String, String>> fullMessages = new ArrayList<>();
        if (systemPrompt != null && !systemPrompt.isBlank()) {
            fullMessages.add(Map.of("role", "system", "content", systemPrompt));
        }
        fullMessages.addAll(messages);

        Map<String, Object> body = new HashMap<>();
        body.put("model", model);
        body.put("messages", fullMessages);
        body.put("max_tokens", 1500);
        body.put("temperature", 0.7);

        HttpEntity<Map<String, Object>> request = new HttpEntity<>(body, headers);

        try {
            ResponseEntity<String> response = restTemplate.postForEntity(apiUrl, request, String.class);
            JsonNode root = objectMapper.readTree(response.getBody());
            return root.path("choices").get(0).path("message").path("content").asText();
        } catch (Exception e) {
            log.error("OpenAI API call failed: {}", e.getMessage());
            throw new RuntimeException("AI service unavailable. Please try again.", e);
        }
    }

    // ── Structured JSON response ───────────────────────────────
    public <T> T completeAsJson(String systemPrompt, String userMessage, Class<T> clazz) {
        String raw = complete(systemPrompt, userMessage);
        // strip markdown fences if present
        raw = raw.replaceAll("(?s)```json\\s*", "").replaceAll("```", "").trim();
        try {
            return objectMapper.readValue(raw, clazz);
        } catch (Exception e) {
            log.error("Failed to parse OpenAI JSON response: {}", raw);
            throw new RuntimeException("Failed to parse AI response as JSON", e);
        }
    }

    // ── Resume analysis prompt ────────────────────────────────
    public Map<String, Object> analyzeResume(String resumeText, String targetRole) {
        String system = "You are an expert technical recruiter and resume coach. Return ONLY valid JSON, no markdown.";
        String user = String.format("""
            Analyze this resume for a %s position.
            Return ONLY valid JSON:
            {
              "score": <0-100>,
              "summary": "<2 sentence assessment>",
              "strengths": ["...","...","..."],
              "improvements": ["...","...","..."],
              "skills": [{"name":"<skill>","level":<1-5>}],
              "keywords_missing": ["...","...","..."],
              "ats_score": <0-100>,
              "sections": {"education":<0-100>,"experience":<0-100>,"skills":<0-100>,"projects":<0-100>}
            }

            Resume:
            %s
            """, targetRole, resumeText.substring(0, Math.min(resumeText.length(), 3000)));

        return completeAsJson(system, user, Map.class);
    }

    // ── Roadmap generation prompt ─────────────────────────────
    public Map<String, Object> generateRoadmap(String targetRole, String level, int timelineMonths) {
        String system = "You are a senior engineering career coach. Return ONLY valid JSON, no markdown.";
        String user = String.format("""
            Create a %d-month interview prep roadmap for a %s candidate targeting %s.
            Return ONLY valid JSON:
            {
              "title": "<roadmap title>",
              "phases": [
                {
                  "phase": <number>,
                  "title": "<phase title>",
                  "duration": "<e.g. Weeks 1-3>",
                  "status": "upcoming",
                  "topics": ["topic1","topic2","topic3"],
                  "resources": ["resource1","resource2"],
                  "milestone": "<key achievement>"
                }
              ],
              "tips": ["tip1","tip2","tip3"]
            }
            """, timelineMonths, level, targetRole);

        return completeAsJson(system, user, Map.class);
    }
}
