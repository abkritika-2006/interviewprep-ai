package com.interviewprep.repository;

import com.interviewprep.model.Roadmap;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface RoadmapRepository
        extends JpaRepository<Roadmap, UUID> {

    List<Roadmap> findByUserIdOrderByCreatedAtDesc(UUID userId);
}