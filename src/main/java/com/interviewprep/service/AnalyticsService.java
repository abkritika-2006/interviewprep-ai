package com.interviewprep.service;

import com.interviewprep.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
@RequiredArgsConstructor
public class AnalyticsService {

    private final UserProblemProgressRepository progressRepo;
    private final InterviewSessionRepository sessionRepo;
    private final ResumeRepository resumeRepo;

    public Map<String, Object> getDashboardStats(UUID userId) {

        long solved =
                progressRepo.countByUserIdAndStatus(
                        userId,
                        "SOLVED"
                );

        long attempted =
                progressRepo.countByUserIdAndStatus(
                        userId,
                        "ATTEMPTED"
                );

        long sessions =
                sessionRepo.countByUserId(userId);

        List<Object[]> byCategory =
                progressRepo.countSolvedByCategory(userId);

        Map<String, Long> categoryMap =
                new LinkedHashMap<>();

        byCategory.forEach(
                row -> categoryMap.put(
                        (String) row[0],
                        (Long) row[1]
                )
        );

        var resumes =
                resumeRepo.findByUserIdOrderByCreatedAtDesc(userId);

        Integer latestScore =
                resumes.isEmpty()
                        ? null
                        : resumes.get(0).getOverallScore();

        Map<String, Object> stats =
                new LinkedHashMap<>();

        stats.put("solved", solved);
        stats.put("attempted", attempted);
        stats.put("totalSessions", sessions);
        stats.put("latestResumeScore", latestScore);
        stats.put("solvedByCategory", categoryMap);

        return stats;
    }
}
