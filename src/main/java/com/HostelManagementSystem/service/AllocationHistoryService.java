package com.HostelManagementSystem.service;

import com.HostelManagementSystem.entity.*;
import com.HostelManagementSystem.repository.AllocationHistoryRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import java.time.Instant;

@Service
public class AllocationHistoryService {
    private final AllocationHistoryRepository history;
    public AllocationHistoryService(AllocationHistoryRepository history) { this.history = history; }

    @Transactional(propagation = Propagation.MANDATORY)
    public void record(int studentId, Integer from, Integer to) {
        AllocationHistory entry = new AllocationHistory();
        entry.setStudentId(studentId);
        entry.setFromRoomId(from);
        entry.setToRoomId(to);
        entry.setAction(to == null ? AllocationAction.VACATED :
                from == null ? AllocationAction.ASSIGNED : AllocationAction.TRANSFERRED);
        entry.setOccurredAt(Instant.now());
        history.save(entry);
    }

    @Transactional(readOnly = true)
    public Page<AllocationHistory> forStudent(int id, Pageable pageable) {
        return history.findByStudentIdOrderByIdDesc(id, pageable);
    }
}
