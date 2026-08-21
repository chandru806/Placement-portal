package com.campus.placement.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Entity
@Table(name = "students")
@Data
public class Student {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String fullName;

    @Column(unique = true, nullable = false)
    private String registerNumber;

    private String rollNumber;

    @Column(unique = true, nullable = false)
    private String email;

    @Column(nullable = false)
    private String password;

    private String mobileNumber;

    private String department;

    private String year;

    private Double cgpa;

    @Column(length = 500)
    private String skills;

    @Column(length = 2000)
    private String aboutYourself;

    private String imageUrl;

    private String resumeUrl;

    private LocalDateTime createdAt = LocalDateTime.now();
}
