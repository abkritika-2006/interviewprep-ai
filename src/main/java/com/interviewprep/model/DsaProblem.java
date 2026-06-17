package com.interviewprep.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "dsa_problems")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class DsaProblem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String category;

    @Column(nullable = false)
    private String difficulty;

    private String link;

    @Column(name = "is_default")
    @Builder.Default
    private Boolean isDefault = false;
}
