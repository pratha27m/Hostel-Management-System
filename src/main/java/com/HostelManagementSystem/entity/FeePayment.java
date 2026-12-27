package com.HostelManagementSystem.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import java.time.Instant;
import java.math.BigDecimal;

@Entity
@Getter
@Setter
@NoArgsConstructor
@Table(indexes = @Index(name = "idx_payment_fee", columnList = "fee_id"))
public class FeePayment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private long feeId;
    @Column(precision = 12, scale = 2, nullable = false)
    private BigDecimal amount;
    private Instant paidAt;
}
