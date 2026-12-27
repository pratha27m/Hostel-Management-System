package com.HostelManagementSystem.service;

import com.HostelManagementSystem.dto.ModuleRequests.CreateLeave;
import com.HostelManagementSystem.dto.ModuleRequests.DecideLeave;
import com.HostelManagementSystem.entity.LeaveRequest;
import com.HostelManagementSystem.entity.LeaveStatus;
import com.HostelManagementSystem.exception.ResourceNotFoundException;
import com.HostelManagementSystem.repository.LeaveRequestRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Instant;

@Service
public class LeaveService {
    private final LeaveRequestRepository requests;
    private final StudentLookup students;
    public LeaveService(LeaveRequestRepository requests, StudentLookup students) {
        this.requests = requests;
        this.students = students;
    }

    @Transactional
    public LeaveRequest create(CreateLeave input) {
        students.requireStudent(input.studentId());
        LeaveRequest request = new LeaveRequest();
        request.setStudentId(input.studentId());
        request.setStartDate(input.startDate());
        request.setEndDate(input.endDate());
        request.setReason(input.reason());
        request.setStatus(LeaveStatus.PENDING);
        request.setCreatedAt(Instant.now());
        return requests.save(request);
    }

    @Transactional
    public LeaveRequest decide(long id, DecideLeave input) {
        LeaveRequest request = requests.findForUpdate(id)
                .orElseThrow(() -> new ResourceNotFoundException("Leave request not found"));
        if (request.getStatus() != LeaveStatus.PENDING)
            throw new IllegalArgumentException("Leave request already has a decision");
        request.setStatus(input.status());
        return request;
    }

    @Transactional(readOnly = true)
    public Page<LeaveRequest> list(Integer studentId, Pageable pageable) {
        return studentId == null ? requests.findAll(pageable) : requests.findByStudentId(studentId, pageable);
    }
}
