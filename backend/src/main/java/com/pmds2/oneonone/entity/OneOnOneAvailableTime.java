package com.pmds2.oneonone.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "one_on_one_available_times")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class OneOnOneAvailableTime {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "one_on_one_id", nullable = false)
    private OneOnOne oneOnOne;

    @ManyToOne
    @JoinColumns({
            @JoinColumn(name = "proposed_by_bu", referencedColumnName = "bu"),
            @JoinColumn(name = "proposed_by_emplid", referencedColumnName = "emplid"),
            @JoinColumn(name = "proposed_by_rcd", referencedColumnName = "rcd")
    })
    private User proposedBy;

    @Column(name = "available_start_time", nullable = false)
    private LocalDateTime availableStartTime;

    @Column(name = "available_end_time", nullable = false)
    private LocalDateTime availableEndTime;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}

