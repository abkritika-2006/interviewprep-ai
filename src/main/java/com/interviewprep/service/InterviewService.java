package com.interviewprep.service;

import com.interviewprep.model.*;
import com.interviewprep.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;

@Service
@RequiredArgsConstructor
public class InterviewService {

    private final InterviewSessionRepository sessionRepo;
    private final OpenAIService openAIService;

    private static final Map<String, String> SYSTEM_PROMPTS =
            Map.of(
                    "BEHAVIORAL",
                    "You are an expert technical interviewer conducting a behavioral interview. Ask one question at a time using the STAR method.",
                    "TECHNICAL",
                    "You are an expert technical interviewer. Ask one technical question at a time.",
                    "SYSTEM_DESIGN",
                    "You are a senior engineer conducting a system design interview."
            );

    public InterviewSession startSession(
            User user,
            String mode,
            String targetRole
    ) {

        InterviewSession session =
                InterviewSession.builder()
                        .user(user)
                        .mode(mode.toUpperCase())
                        .targetRole(targetRole)
                        .build();

        session = sessionRepo.save(session);

        String opening =
                openAIService.complete(
                        SYSTEM_PROMPTS.getOrDefault(
                                mode.toUpperCase(),
                                SYSTEM_PROMPTS.get("BEHAVIORAL")
                        ),
                        "Start the interview with a warm introduction and the first question."
                );

        InterviewMessage aiMsg =
                InterviewMessage.builder()
                        .session(session)
                        .role("ASSISTANT")
                        .content(opening)
                        .build();

        session.getMessages().add(aiMsg);

        return sessionRepo.save(session);
    }

    public InterviewSession sendMessage(
            UUID sessionId,
            String userContent
    ) {

        InterviewSession session =
                sessionRepo.findById(sessionId)
                        .orElseThrow(
                                () -> new RuntimeException("Session not found")
                        );

        List<Map<String, String>> history =
                new ArrayList<>();

        session.getMessages().forEach(
                m -> history.add(
                        Map.of(
                                "role",
                                "ASSISTANT".equals(m.getRole())
                                        ? "assistant"
                                        : "user",
                                "content",
                                m.getContent()
                        )
                )
        );

        history.add(
                Map.of(
                        "role",
                        "user",
                        "content",
                        userContent
                )
        );

        session.getMessages().add(
                InterviewMessage.builder()
                        .session(session)
                        .role("USER")
                        .content(userContent)
                        .build()
        );

        String aiResponse =
                openAIService.complete(
                        SYSTEM_PROMPTS.getOrDefault(
                                session.getMode(),
                                SYSTEM_PROMPTS.get("BEHAVIORAL")
                        ),
                        history
                );

        session.getMessages().add(
                InterviewMessage.builder()
                        .session(session)
                        .role("ASSISTANT")
                        .content(aiResponse)
                        .build()
        );

        return sessionRepo.save(session);
    }

    public InterviewSession endSession(UUID sessionId) {

        InterviewSession session =
                sessionRepo.findById(sessionId)
                        .orElseThrow(
                                () -> new RuntimeException("Session not found")
                        );

        session.setEndedAt(LocalDateTime.now());

        return sessionRepo.save(session);
    }

    public List<InterviewSession> getUserSessions(UUID userId) {
        return sessionRepo.findByUserIdOrderByStartedAtDesc(userId);
    }
}