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
public class AdminProfile {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, length = 120)
    private String fullName;
    @Column(nullable = false, length = 255)
    private String email;
    @Column(nullable = false, length = 120)
    private String department;
    @Column(nullable = false, updatable = false)
    private Instant createdAt;
}
