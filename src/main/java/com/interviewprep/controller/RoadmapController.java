package com.interviewprep.controller;

import com.interviewprep.model.Roadmap;
import com.interviewprep.model.User;
import com.interviewprep.service.RoadmapService;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/roadmap")
@RequiredArgsConstructor
public class RoadmapController {

    private final RoadmapService roadmapService;

    @Data
    static class GenerateRequest {
        private String targetRole;
        private String level;
        private int timelineMonths;
    }

    @PostMapping("/generate")
    public ResponseEntity<Roadmap> generate(
            @AuthenticationPrincipal User user,
            @RequestBody GenerateRequest req
    ) {

        return ResponseEntity.ok(
                roadmapService.generateRoadmap(
                        user,
                        req.getTargetRole(),
                        req.getLevel(),
                        req.getTimelineMonths()
                )
        );
    }

    @GetMapping
    public ResponseEntity<List<Roadmap>> getUserRoadmaps(
            @AuthenticationPrincipal User user
    ) {

        return ResponseEntity.ok(
                roadmapService.getUserRoadmaps(user.getId())
        );
    }
}