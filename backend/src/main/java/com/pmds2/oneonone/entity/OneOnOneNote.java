package com.pmds2.oneonone.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "one_on_one_notes")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class OneOnOneNote {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "one_on_one_id", nullable = false)
    private OneOnOne oneOnOne;

    @ManyToOne
    @JoinColumns({
            @JoinColumn(name = "author_bu", referencedColumnName = "bu"),
            @JoinColumn(name = "author_emplid", referencedColumnName = "emplid"),
            @JoinColumn(name = "author_rcd", referencedColumnName = "rcd")
    })
    private User author;

    @Column(name = "title", length = 200)
    private String title;

    @Column(name = "content", columnDefinition = "TEXT")
    private String content;

    @Column(name = "is_shared", nullable = false)
    private Boolean isShared = false;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}

