package com.interviewprep.service;

import com.interviewprep.model.Resume;
import com.interviewprep.model.User;
import com.interviewprep.repository.ResumeRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class ResumeService {

    private final ResumeRepository resumeRepository;
    private final OpenAIService openAIService;

    // ── Upload & extract text ─────────────────────────────────
    public Resume uploadResume(User user, MultipartFile file, String targetRole) throws IOException {
        String rawText = extractText(file);

        Resume resume = Resume.builder()
                .user(user)
                .fileName(file.getOriginalFilename())
                .rawText(rawText)
                .targetRole(targetRole)
                .build();

        return resumeRepository.save(resume);
    }

    // ── Extract text from PDF or plain text ──────────────────
    private String extractText(MultipartFile file) throws IOException {
        String name = file.getOriginalFilename() != null ? file.getOriginalFilename().toLowerCase() : "";
        if (name.endsWith(".pdf")) {
            try (PDDocument doc = org.apache.pdfbox.Loader.loadPDF(file.getBytes())) {
                return new PDFTextStripper().getText(doc);
            }
        }
        // .txt or .doc treated as plain text
        return new String(file.getBytes());
    }

    // ── Run AI analysis on a saved resume ────────────────────
    public Resume analyzeResume(UUID resumeId) {
        Resume resume = resumeRepository.findById(resumeId)
                .orElseThrow(() -> new RuntimeException("Resume not found"));

        Map<String, Object> analysis = openAIService.analyzeResume(resume.getRawText(), resume.getTargetRole());

        resume.setAnalysisJson(analysis);
        resume.setOverallScore(toInt(analysis.get("score")));
        resume.setAtsScore(toInt(analysis.get("ats_score")));

        return resumeRepository.save(resume);
    }

    // ── Analyze pasted text without uploading a file ──────────
    public Resume analyzeText(User user, String resumeText, String targetRole) {
        Map<String, Object> analysis = openAIService.analyzeResume(resumeText, targetRole);

        Resume resume = Resume.builder()
                .user(user)
                .rawText(resumeText)
                .targetRole(targetRole)
                .analysisJson(analysis)
                .overallScore(toInt(analysis.get("score")))
                .atsScore(toInt(analysis.get("ats_score")))
                .build();

        return resumeRepository.save(resume);
    }

    public List<Resume> getUserResumes(UUID userId) {
        return resumeRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }

    private int toInt(Object val) {
        if (val instanceof Number n) return n.intValue();
        return 0;
    }
}
