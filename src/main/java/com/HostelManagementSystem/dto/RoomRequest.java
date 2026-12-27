package com.HostelManagementSystem.dto;

public record RoomRequest(int roomNumber, int capacity) {
    public RoomRequest {
        if (roomNumber <= 0 || capacity <= 0)
            throw new IllegalArgumentException("Room number and capacity must be positive");
    }
}
