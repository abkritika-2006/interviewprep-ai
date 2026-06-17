package com.interviewprep.repository;

import com.interviewprep.model.InterviewSession;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface InterviewSessionRepository
        extends JpaRepository<InterviewSession, UUID> {

    List<InterviewSession> findByUserIdOrderByStartedAtDesc(UUID userId);

    long countByUserId(UUID userId);
}