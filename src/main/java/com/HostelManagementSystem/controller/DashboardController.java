package com.HostelManagementSystem.controller;

import com.HostelManagementSystem.dto.OccupancySummary;
import com.HostelManagementSystem.service.RoomService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class DashboardController {
    private final RoomService rooms;

    public DashboardController(RoomService rooms) { this.rooms = rooms; }

    @GetMapping({"/api/dashboard/occupancy", "/api/admin/dashboard/occupancy"})
    public OccupancySummary occupancy() { return rooms.getOccupancySummary(); }
}
