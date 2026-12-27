package com.HostelManagementSystem.service;

import com.HostelManagementSystem.dto.ModuleRequests.CreateMaintenance;
import com.HostelManagementSystem.dto.ModuleRequests.UpdateMaintenance;
import com.HostelManagementSystem.entity.MaintenanceRequest;
import com.HostelManagementSystem.entity.MaintenanceStatus;
import com.HostelManagementSystem.exception.ResourceNotFoundException;
import com.HostelManagementSystem.repository.MaintenanceRequestRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Instant;

@Service
public class MaintenanceService {
    private final MaintenanceRequestRepository requests;
    private final StudentLookup students;
    public MaintenanceService(MaintenanceRequestRepository requests, StudentLookup students) {
        this.requests = requests;
        this.students = students;
    }

    @Transactional
    public MaintenanceRequest create(CreateMaintenance input) {
        students.requireStudent(input.studentId());
        MaintenanceRequest request = new MaintenanceRequest();
        request.setStudentId(input.studentId());
        request.setDescription(input.description());
        request.setStatus(MaintenanceStatus.OPEN);
        request.setCreatedAt(Instant.now());
        request.setUpdatedAt(request.getCreatedAt());
        return requests.save(request);
    }

    @Transactional
    public MaintenanceRequest update(long id, UpdateMaintenance input) {
        MaintenanceRequest request = requests.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Maintenance request not found"));
        request.setStatus(input.status());
        request.setAssignedStaff(input.assignedStaff());
        request.setUpdatedAt(Instant.now());
        return request;
    }

    @Transactional(readOnly = true)
    public Page<MaintenanceRequest> list(Integer studentId, Pageable pageable) {
        return studentId == null ? requests.findAll(pageable) : requests.findByStudentId(studentId, pageable);
    }
}
