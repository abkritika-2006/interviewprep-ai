package com.interviewprep.repository;

import com.interviewprep.model.UserProblemProgress;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface UserProblemProgressRepository
        extends JpaRepository<UserProblemProgress, UUID> {

    List<UserProblemProgress> findByUserId(UUID userId);

    Optional<UserProblemProgress> findByUserIdAndProblemId(
            UUID userId,
            Integer problemId
    );

    @Query("""
            SELECT COUNT(p)
            FROM UserProblemProgress p
            WHERE p.user.id = :userId
            AND p.status = :status
            """)
    long countByUserIdAndStatus(
            UUID userId,
            String status
    );

    @Query("""
            SELECT p.problem.category, COUNT(p)
            FROM UserProblemProgress p
            WHERE p.user.id = :userId
            AND p.status = 'SOLVED'
            GROUP BY p.problem.category
            """)
    List<Object[]> countSolvedByCategory(UUID userId);
}