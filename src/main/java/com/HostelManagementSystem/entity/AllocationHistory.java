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
@Table(indexes = @Index(name = "idx_allocation_student", columnList = "student_id"))
public class AllocationHistory {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private int studentId;
    private Integer fromRoomId;
    private Integer toRoomId;
    @Enumerated(EnumType.STRING)
    private AllocationAction action;
    private Instant occurredAt;
}
