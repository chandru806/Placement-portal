package com.campus.placement.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "jobs")
@Data
public class Job {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String companyName;

    private String role;

    @Column(length = 1000)
    private String jobLink;

    @Column(length = 3000)
    private String description;

    /** Comma separated department codes, or ALL */
    private String eligibleDepartments;

    /** Comma separated years, or ALL */
    private String eligibleYears;

    private Double minCgpa;

    private LocalDate lastDateToApply;

    private LocalDateTime postedDate = LocalDateTime.now();

    @ManyToOne
    @JoinColumn(name = "posted_by")
    private Officer postedBy;
}
