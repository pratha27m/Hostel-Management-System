package com.HostelManagementSystem.controller;

import com.HostelManagementSystem.dto.RoomDTO;
import com.HostelManagementSystem.dto.RoomRequest;
import com.HostelManagementSystem.service.RoomService;
import org.springframework.http.HttpStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping({"/rooms", "/api/rooms", "/api/admin/rooms"})
public class RoomController {
    private final RoomService service;
    public RoomController(RoomService service) { this.service = service; }

    @GetMapping
    public List<RoomDTO> getAllRooms() { return service.getAllRooms(); }

    @GetMapping("/available")
    public Page<RoomDTO> getAvailableRooms(@RequestParam(defaultValue = "0") int page,
                                           @RequestParam(defaultValue = "20") int size) {
        if (page < 0 || size < 1 || size > 100) throw new IllegalArgumentException("Invalid page or size");
        return service.getAvailableRooms(PageRequest.of(page, size));
    }

    @GetMapping("/{id}")
    public RoomDTO getRoomById(@PathVariable int id) { return service.getRoomById(id); }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public RoomDTO createRoom(@RequestBody RoomRequest request) { return service.createRoom(request); }

    @PatchMapping("/{id}/capacity")
    public RoomDTO updateCapacity(@PathVariable int id, @RequestParam int capacity) {
        return service.updateCapacity(id, capacity);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteRoom(@PathVariable int id) { service.deleteRoom(id); }
}
