package com.campus.placement.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Entity
@Table(name = "announcements")
@Data
public class Announcement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Column(length = 3000, nullable = false)
    private String content;

    @Enumerated(EnumType.STRING)
    private AnnouncementType type = AnnouncementType.PLACEMENT_NEWS;

    private LocalDateTime postedDate = LocalDateTime.now();

    @ManyToOne
    @JoinColumn(name = "posted_by")
    private Officer postedBy;

    public enum AnnouncementType {
        MOU, GO, PLACEMENT_NEWS, GENERAL
    }
}
