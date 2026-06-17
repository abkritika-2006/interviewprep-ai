package com.interviewprep.service;

import com.interviewprep.model.*;
import com.interviewprep.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;

@Service
@RequiredArgsConstructor
public class DsaService {

    private final DsaProblemRepository problemRepo;
    private final UserProblemProgressRepository progressRepo;
    private final OpenAIService openAIService;

    public List<DsaProblem> getAllProblems() {
        return problemRepo.findAll();
    }

    public List<DsaProblem> getProblemsByCategory(String category) {
        return problemRepo.findByCategory(category);
    }

    public List<Map<String, Object>> getProblemsForUser(UUID userId) {

        List<DsaProblem> problems = problemRepo.findAll();
        List<UserProblemProgress> progress =
                progressRepo.findByUserId(userId);

        Map<Integer, String> statusMap = new HashMap<>();

        progress.forEach(
                p -> statusMap.put(
                        p.getProblem().getId(),
                        p.getStatus()
                )
        );

        return problems.stream().map(prob -> {

            Map<String, Object> m = new LinkedHashMap<>();

            m.put("id", prob.getId());
            m.put("name", prob.getName());
            m.put("category", prob.getCategory());
            m.put("difficulty", prob.getDifficulty());
            m.put("link", prob.getLink());

            m.put(
                    "status",
                    statusMap.getOrDefault(
                            prob.getId(),
                            "UNSOLVED"
                    )
            );

            return m;

        }).toList();
    }

    public UserProblemProgress updateStatus(
            UUID userId,
            Integer problemId,
            String status
    ) {

        DsaProblem problem = problemRepo.findById(problemId)
                .orElseThrow(
                        () -> new RuntimeException("Problem not found")
                );

        UserProblemProgress progress = progressRepo
                .findByUserIdAndProblemId(
                        userId,
                        problemId
                )
                .orElseGet(
                        () -> UserProblemProgress.builder()
                                .user(new User())
                                .problem(problem)
                                .build()
                );

        progress.setStatus(status.toUpperCase());

        if ("SOLVED".equals(status.toUpperCase())) {
            progress.setSolvedAt(LocalDateTime.now());
        }

        return progressRepo.save(progress);
    }

    public String getHint(Integer problemId) {

        DsaProblem problem = problemRepo.findById(problemId)
                .orElseThrow(
                        () -> new RuntimeException("Problem not found")
                );

        return openAIService.complete(
                "You are a helpful coding mentor. Give a 2-3 sentence hint without revealing the full solution.",
                String.format(
                        "Give a concise hint for LeetCode problem: \"%s\" (%s difficulty).",
                        problem.getName(),
                        problem.getDifficulty()
                )
        );
    }

    public DsaProblem addCustomProblem(
            String name,
            String category,
            String difficulty,
            String link
    ) {

        return problemRepo.save(
                DsaProblem.builder()
                        .name(name)
                        .category(category)
                        .difficulty(difficulty)
                        .link(link)
                        .isDefault(false)
                        .build()
        );
    }
}