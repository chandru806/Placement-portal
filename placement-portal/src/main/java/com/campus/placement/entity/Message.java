package com.campus.placement.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Entity
@Table(name = "messages")
@Data
public class Message {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    private String department;

    private String registerNumber;

    private String year;

    @Column(length = 2000, nullable = false)
    private String description;

    private LocalDateTime sentDate = LocalDateTime.now();

    private boolean readByOfficer = false;
}
