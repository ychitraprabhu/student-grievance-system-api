package com.san.grievanceportal.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Getter
@Setter
public class GrievanceHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "grievance_id")
    private Grievance grievance;

    @Enumerated(EnumType.STRING)
    private GrievanceStatus oldStatus;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private GrievanceStatus newStatus;

    @ManyToOne
    @JoinColumn(name = "changed_by_id")
    private User changedBy;

    @Column(nullable = false)
    private LocalDateTime changedAt;
}