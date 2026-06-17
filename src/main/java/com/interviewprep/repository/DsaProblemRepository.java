package com.interviewprep.repository;

import com.interviewprep.model.DsaProblem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DsaProblemRepository extends JpaRepository<DsaProblem, Integer> {

    List<DsaProblem> findByCategory(String category);

    List<DsaProblem> findByDifficulty(String difficulty);

    List<DsaProblem> findByIsDefaultTrue();
}