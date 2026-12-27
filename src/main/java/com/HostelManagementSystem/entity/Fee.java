package com.HostelManagementSystem.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import java.time.LocalDate;
import java.math.BigDecimal;

@Entity
@Getter
@Setter
@NoArgsConstructor
@Table(uniqueConstraints = @UniqueConstraint(name = "uq_fee_student_month", columnNames = {"student_id", "billing_month"}))
public class Fee {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private int studentId;
    private LocalDate billingMonth;
    @Column(precision = 12, scale = 2, nullable = false)
    private BigDecimal amount;
    @Column(precision = 12, scale = 2, nullable = false)
    private BigDecimal paidAmount;
}
