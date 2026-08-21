package com.campus.placement.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "officers")
@Data
public class Officer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String fullName;

    @Column(unique = true, nullable = false)
    private String email;

    @Column(nullable = false)
    private String password;
}
