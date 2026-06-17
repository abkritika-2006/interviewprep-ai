package com.interviewprep.model;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "user_problem_progress",
       uniqueConstraints = @UniqueConstraint(columnNames = {"user_id","problem_id"}))
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class UserProblemProgress {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "problem_id", nullable = false)
    private DsaProblem problem;

    @Column(nullable = false)
    @Builder.Default
    private String status = "UNSOLVED";   // UNSOLVED | ATTEMPTED | SOLVED

    @Column(columnDefinition = "TEXT")
    private String notes;

    @Column(name = "solved_at")
    private LocalDateTime solvedAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}
