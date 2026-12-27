package com.HostelManagementSystem.dto;

public record RoomSummary(int id, int roomNumber, int capacity, long studentCount) {
    public RoomDTO toDTO() {
        RoomDTO dto = new RoomDTO();
        dto.setId(id);
        dto.setRoomNumber(roomNumber);
        dto.setCapacity(capacity);
        dto.setCurrentOccupancy(Math.toIntExact(studentCount));
        dto.setStudentCount(Math.toIntExact(studentCount));
        return dto;
    }
}
