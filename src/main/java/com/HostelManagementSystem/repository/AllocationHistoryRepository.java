package com.HostelManagementSystem.repository;

import com.HostelManagementSystem.entity.AllocationHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface AllocationHistoryRepository extends JpaRepository<AllocationHistory, Long> {
    Page<AllocationHistory> findByStudentIdOrderByIdDesc(int studentId, Pageable pageable);
}
