package com.pmds2.oneonone.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "one_on_ones")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class OneOnOne {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumns({
            @JoinColumn(name = "requester_bu", referencedColumnName = "bu"),
            @JoinColumn(name = "requester_emplid", referencedColumnName = "emplid"),
            @JoinColumn(name = "requester_rcd", referencedColumnName = "rcd")
    })
    private User requester;

    @ManyToOne
    @JoinColumns({
            @JoinColumn(name = "receiver_bu", referencedColumnName = "bu"),
            @JoinColumn(name = "receiver_emplid", referencedColumnName = "emplid"),
            @JoinColumn(name = "receiver_rcd", referencedColumnName = "rcd")
    })
    private User receiver;

    @Column(name = "title", length = 200)
    private String title;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20, nullable = false)
    private OneOnOneStatus status = OneOnOneStatus.PENDING;

    @Column(name = "scheduled_at")
    private LocalDateTime scheduledAt;

    @Column(name = "duration_minutes")
    private Integer durationMinutes = 30; // 기본값 30분

    @Column(name = "requested_at", nullable = false)
    private LocalDateTime requestedAt;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (requestedAt == null) {
            requestedAt = LocalDateTime.now();
        }
        // title이 없으면 자동 생성
        if (title == null || title.trim().isEmpty()) {
            if (requester != null && requester.getName() != null) {
                title = requester.getName() + "의 1on1 신청";
            } else {
                title = "1on1 신청";
            }
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public enum OneOnOneStatus {
        PENDING, ACCEPTED, REJECTED, CANCELLED
    }
}

