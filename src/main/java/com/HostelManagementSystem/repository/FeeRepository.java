package com.HostelManagementSystem.repository;

import com.HostelManagementSystem.entity.Fee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface FeeRepository extends JpaRepository<Fee, Long> {
    boolean existsByStudentIdAndBillingMonth(int studentId, java.time.LocalDate billingMonth);
    Page<Fee> findByStudentId(int studentId, Pageable pageable);
    @Query("select f from Fee f where f.paidAmount < f.amount")
    Page<Fee> findOutstanding(Pageable pageable);
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select f from Fee f where f.id = :id")
    Optional<Fee> findForUpdate(@Param("id") long id);
    @Query("select count(f) from Fee f where f.paidAmount < f.amount")
    long countOutstanding();
}
