package com.interviewprep.controller;

import com.interviewprep.model.InterviewSession;
import com.interviewprep.model.User;
import com.interviewprep.service.InterviewService;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/interview")
@RequiredArgsConstructor
public class InterviewController {

    private final InterviewService interviewService;

    @Data
    static class StartRequest {
        private String mode;
        private String targetRole;
    }

    @Data
    static class MessageRequest {
        private String content;
    }

    @PostMapping("/start")
    public ResponseEntity<InterviewSession> start(
            @AuthenticationPrincipal User user,
            @RequestBody StartRequest req
    ) {

        return ResponseEntity.ok(
                interviewService.startSession(
                        user,
                        req.getMode(),
                        req.getTargetRole()
                )
        );
    }

    @PostMapping("/{sessionId}/message")
    public ResponseEntity<InterviewSession> message(
            @PathVariable UUID sessionId,
            @RequestBody MessageRequest req
    ) {

        return ResponseEntity.ok(
                interviewService.sendMessage(
                        sessionId,
                        req.getContent()
                )
        );
    }

    @PostMapping("/{sessionId}/end")
    public ResponseEntity<InterviewSession> end(
            @PathVariable UUID sessionId
    ) {

        return ResponseEntity.ok(
                interviewService.endSession(sessionId)
        );
    }

    @GetMapping
    public ResponseEntity<List<InterviewSession>> getSessions(
            @AuthenticationPrincipal User user
    ) {

        return ResponseEntity.ok(
                interviewService.getUserSessions(user.getId())
        );
    }
}