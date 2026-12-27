package com.HostelManagementSystem.repository;

import com.HostelManagementSystem.entity.FeePayment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface FeePaymentRepository extends JpaRepository<FeePayment, Long> {
    Page<FeePayment> findByFeeIdOrderByIdDesc(long feeId, Pageable pageable);
    @Query("select p from FeePayment p where p.feeId in (select f.id from Fee f where f.studentId = :studentId)")
    Page<FeePayment> findForStudent(@Param("studentId") int studentId, Pageable pageable);
}
