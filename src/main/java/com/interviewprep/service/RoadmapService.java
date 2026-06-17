package com.interviewprep.service;

import com.interviewprep.model.Roadmap;
import com.interviewprep.model.User;
import com.interviewprep.repository.RoadmapRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RoadmapService {

    private final RoadmapRepository roadmapRepo;
    private final OpenAIService openAIService;

    public Roadmap generateRoadmap(
            User user,
            String targetRole,
            String level,
            int timelineMonths
    ) {

        Map<String, Object> roadmapJson =
                openAIService.generateRoadmap(
                        targetRole,
                        level,
                        timelineMonths
                );

        Roadmap roadmap =
                Roadmap.builder()
                        .user(user)
                        .targetRole(targetRole)
                        .level(level.toUpperCase())
                        .timelineMonths(timelineMonths)
                        .roadmapJson(roadmapJson)
                        .build();

        return roadmapRepo.save(roadmap);
    }

    public List<Roadmap> getUserRoadmaps(UUID userId) {
        return roadmapRepo.findByUserIdOrderByCreatedAtDesc(userId);
    }
}