package com.HostelManagementSystem.dto;

public record AdminDashboard(OccupancySummary occupancy, long outstandingFees,
                             long openMaintenanceRequests, long pendingLeaves) {}
