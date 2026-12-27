package com.HostelManagementSystem.service;

import com.HostelManagementSystem.dto.RoomDTO;
import com.HostelManagementSystem.dto.RoomRequest;
import com.HostelManagementSystem.dto.OccupancySummary;
import com.HostelManagementSystem.dto.RoomSummary;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import com.HostelManagementSystem.entity.Room;
import com.HostelManagementSystem.exception.RoomNotEmptyException;
import com.HostelManagementSystem.exception.RoomNotFoundException;
import com.HostelManagementSystem.repository.RoomRepository;
import com.HostelManagementSystem.repository.StudentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class RoomService {
    private final RoomRepository rooms;
    private final StudentRepository students;

    public RoomService(RoomRepository rooms, StudentRepository students) {
        this.rooms = rooms;
        this.students = students;
    }

    @Transactional
    public RoomDTO createRoom(RoomRequest request) {
        if (rooms.existsByRoomNumber(request.roomNumber()))
            throw new IllegalArgumentException("Room number already exists");
        Room room = new Room();
        room.setRoomNumber(request.roomNumber());
        room.setCapacity(request.capacity());
        room.setCurrentOccupancy(0);
        return convertToDTO(rooms.save(room));
    }

    @Transactional(readOnly = true)
    public List<RoomDTO> getAllRooms() {
        return rooms.findSummaries().stream().map(RoomSummary::toDTO).toList();
    }

    @Transactional(readOnly = true)
    public RoomDTO getRoomById(int id) {
        return rooms.findSummary(id).orElseThrow(() -> new RoomNotFoundException("Room not found")).toDTO();
    }

    @Transactional(readOnly = true)
    public Page<RoomDTO> getAvailableRooms(Pageable pageable) {
        return rooms.findAvailable(pageable).map(RoomSummary::toDTO);
    }

    @Transactional(readOnly = true)
    public OccupancySummary getOccupancySummary() {
        long totalRooms = rooms.count();
        long beds = rooms.totalCapacity();
        long assigned = students.countByRoomIsNotNull();
        return new OccupancySummary(totalRooms, beds, assigned, Math.max(0, beds - assigned),
                beds == 0 ? 0.0 : 100.0 * assigned / beds);
    }

    @Transactional
    public RoomDTO updateCapacity(int id, int capacity) {
        Room room = lockRoom(id);
        long count = students.countByRoomId(id);
        if (capacity <= 0 || capacity < count)
            throw new IllegalArgumentException("Capacity must be positive and cover current occupancy");
        room.setCapacity(capacity);
        room.setCurrentOccupancy(Math.toIntExact(count));
        RoomDTO dto = new RoomDTO();
        dto.setId(room.getId());
        dto.setRoomNumber(room.getRoomNumber());
        dto.setCapacity(capacity);
        dto.setCurrentOccupancy(Math.toIntExact(count));
        dto.setStudentCount(Math.toIntExact(count));
        return dto;
    }

    @Transactional
    public void deleteRoom(int id) {
        Room room = lockRoom(id);
        if (students.countByRoomId(id) > 0) throw new RoomNotEmptyException("Room is not empty");
        rooms.delete(room);
    }

    private Room lockRoom(int id) {
        return rooms.findForUpdate(id).orElseThrow(() -> new RoomNotFoundException("Room not found"));
    }

    public RoomDTO convertToDTO(Room room) {
        RoomDTO dto = new RoomDTO();
        int count = Math.toIntExact(students.countByRoomId(room.getId()));
        dto.setId(room.getId());
        dto.setRoomNumber(room.getRoomNumber());
        dto.setCapacity(room.getCapacity());
        dto.setCurrentOccupancy(count);
        dto.setStudentCount(count);
        return dto;
    }
}
