package com.campus.placement.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "project_entries")
@Data
public class ProjectEntry {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    @Column(nullable = false)
    private String name;

    @Column(length = 2000)
    private String about;
}
