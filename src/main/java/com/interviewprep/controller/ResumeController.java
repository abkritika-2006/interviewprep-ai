package com.interviewprep.controller;

import com.interviewprep.model.Resume;
import com.interviewprep.model.User;
import com.interviewprep.service.ResumeService;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/resume")
@RequiredArgsConstructor
public class ResumeController {

    private final ResumeService resumeService;

    @PostMapping("/upload")
    public ResponseEntity<Resume> uploadFile(
            @AuthenticationPrincipal User user,
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "targetRole", defaultValue = "Software Engineer")
            String targetRole
    ) throws Exception {

        Resume resume =
                resumeService.uploadResume(user, file, targetRole);

        return ResponseEntity.ok(resume);
    }

    @PostMapping("/{id}/analyze")
    public ResponseEntity<Resume> analyze(@PathVariable UUID id) {

        return ResponseEntity.ok(
                resumeService.analyzeResume(id)
        );
    }

    @Data
    static class TextRequest {
        private String text;
        private String targetRole;
    }

    @PostMapping("/analyze-text")
    public ResponseEntity<Resume> analyzeText(
            @AuthenticationPrincipal User user,
            @RequestBody TextRequest req
    ) {

        return ResponseEntity.ok(
                resumeService.analyzeText(
                        user,
                        req.getText(),
                        req.getTargetRole()
                )
        );
    }

    @GetMapping
    public ResponseEntity<List<Resume>> getUserResumes(
            @AuthenticationPrincipal User user
    ) {

        return ResponseEntity.ok(
                resumeService.getUserResumes(user.getId())
        );
    }
}