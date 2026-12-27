package com.HostelManagementSystem.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import java.time.Instant;

@Entity
@Getter
@Setter
@NoArgsConstructor
@Table(indexes = @Index(name = "idx_maintenance_student", columnList = "student_id"))
public class MaintenanceRequest {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private int studentId;
    @Column(length = 1000, nullable = false)
    private String description;
    @Enumerated(EnumType.STRING)
    private MaintenanceStatus status;
    private String assignedStaff;
    private Instant createdAt;
    private Instant updatedAt;
}
