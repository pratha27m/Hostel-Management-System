package com.HostelManagementSystem.dto;

public record OccupancySummary(long rooms, long totalBeds, long assignedStudents,
                               long availableBeds, double occupancyPercent) {}
