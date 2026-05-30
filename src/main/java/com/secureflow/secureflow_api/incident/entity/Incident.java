package com.secureflow.secureflow_api.incident.entity;

import com.secureflow.secureflow_api.incident.enums.IncidentStatus;
import com.secureflow.secureflow_api.incident.enums.Severity;
import jakarta.persistence.*;
import lombok.*;
import com.secureflow.secureflow_api.user.entity.User;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "incidents")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Incident {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(updatable = false, nullable = false)
    private UUID id;

    @Column(nullable = false)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Enumerated(EnumType.STRING)
    private Severity severity;

    @Enumerated(EnumType.STRING)
    private IncidentStatus status;

    @Column(columnDefinition = "TEXT")
    private String aiSummary;

    @ManyToOne
    @JoinColumn(name = "created_by")
    private User createdBy;

    private LocalDateTime createdAt;
}