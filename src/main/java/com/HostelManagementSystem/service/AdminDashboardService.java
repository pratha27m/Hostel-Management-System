package com.HostelManagementSystem.service;

import com.HostelManagementSystem.dto.AdminDashboard;
import com.HostelManagementSystem.entity.LeaveStatus;
import com.HostelManagementSystem.entity.MaintenanceStatus;
import com.HostelManagementSystem.repository.FeeRepository;
import com.HostelManagementSystem.repository.LeaveRequestRepository;
import com.HostelManagementSystem.repository.MaintenanceRequestRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AdminDashboardService {
    private final RoomService rooms;
    private final FeeRepository fees;
    private final MaintenanceRequestRepository maintenance;
    private final LeaveRequestRepository leaves;

    public AdminDashboardService(RoomService rooms, FeeRepository fees,
            MaintenanceRequestRepository maintenance, LeaveRequestRepository leaves) {
        this.rooms = rooms;
        this.fees = fees;
        this.maintenance = maintenance;
        this.leaves = leaves;
    }

    @Transactional(readOnly = true)
    public AdminDashboard get() {
        return new AdminDashboard(rooms.getOccupancySummary(), fees.countOutstanding(),
                maintenance.countByStatus(MaintenanceStatus.OPEN), leaves.countByStatus(LeaveStatus.PENDING));
    }
}
