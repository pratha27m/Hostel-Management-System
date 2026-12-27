package com.HostelManagementSystem.controller;

import com.HostelManagementSystem.dto.AdminDashboard;
import com.HostelManagementSystem.service.AdminDashboardService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class AdminDashboardController {
    private final AdminDashboardService dashboard;
    public AdminDashboardController(AdminDashboardService dashboard) { this.dashboard = dashboard; }

    @GetMapping("/api/admin/dashboard")
    public AdminDashboard get() { return dashboard.get(); }
}
