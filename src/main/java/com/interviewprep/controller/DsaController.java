package com.interviewprep.controller;

import com.interviewprep.model.DsaProblem;
import com.interviewprep.model.User;
import com.interviewprep.service.DsaService;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/dsa")
@RequiredArgsConstructor
public class DsaController {

    private final DsaService dsaService;

    @GetMapping
    public ResponseEntity<List<Map<String, Object>>> getProblems(
            @AuthenticationPrincipal User user
    ) {

        return ResponseEntity.ok(
                dsaService.getProblemsForUser(user.getId())
        );
    }

    @Data
    static class StatusRequest {
        private String status;
    }

    @PatchMapping("/{problemId}/status")
    public ResponseEntity<?> updateStatus(
            @AuthenticationPrincipal User user,
            @PathVariable Integer problemId,
            @RequestBody StatusRequest req
    ) {

        return ResponseEntity.ok(
                dsaService.updateStatus(
                        user.getId(),
                        problemId,
                        req.getStatus()
                )
        );
    }

    @GetMapping("/{problemId}/hint")
    public ResponseEntity<Map<String, String>> getHint(
            @PathVariable Integer problemId
    ) {

        String hint = dsaService.getHint(problemId);

        return ResponseEntity.ok(
                Map.of("hint", hint)
        );
    }

    @Data
    static class AddProblemRequest {
        private String name;
        private String category;
        private String difficulty;
        private String link;
    }

    @PostMapping
    public ResponseEntity<DsaProblem> addProblem(
            @RequestBody AddProblemRequest req
    ) {

        return ResponseEntity.ok(
                dsaService.addCustomProblem(
                        req.getName(),
                        req.getCategory(),
                        req.getDifficulty(),
                        req.getLink()
                )
        );
    }
}