package com.HostelManagementSystem.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import java.time.Instant;
import java.time.LocalDate;

@Entity
@Getter
@Setter
@NoArgsConstructor
@Table(indexes = @Index(name = "idx_leave_student", columnList = "student_id"))
public class LeaveRequest {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private int studentId;
    private LocalDate startDate;
    private LocalDate endDate;
    @Column(length = 1000, nullable = false)
    private String reason;
    @Enumerated(EnumType.STRING)
    private LeaveStatus status;
    private Instant createdAt;
}
