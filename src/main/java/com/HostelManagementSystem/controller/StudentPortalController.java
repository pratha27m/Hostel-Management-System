package com.HostelManagementSystem.controller;

import com.HostelManagementSystem.dto.ModuleRequests.CreateLeave;
import com.HostelManagementSystem.dto.ModuleRequests.CreateMaintenance;
import com.HostelManagementSystem.dto.RoomDTO;
import com.HostelManagementSystem.dto.StudentDTO;
import com.HostelManagementSystem.entity.*;
import com.HostelManagementSystem.service.*;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;

@RestController
@RequestMapping("/api/student/{studentId}")
public class StudentPortalController {
    private final StudentService students;
    private final RoomService rooms;
    private final FeeService fees;
    private final MaintenanceService maintenance;
    private final LeaveService leaves;
    private final AllocationHistoryService history;

    public StudentPortalController(StudentService students, RoomService rooms, FeeService fees,
            MaintenanceService maintenance, LeaveService leaves, AllocationHistoryService history) {
        this.students = students;
        this.rooms = rooms;
        this.fees = fees;
        this.maintenance = maintenance;
        this.leaves = leaves;
        this.history = history;
    }

    public record MaintenanceInput(String description) {}
    public record LeaveInput(LocalDate startDate, LocalDate endDate, String reason) {}

    @GetMapping("/profile")
    public StudentDTO profile(@PathVariable int studentId) { return students.getStudentById(studentId); }

    @GetMapping("/room")
    public RoomDTO room(@PathVariable int studentId) {
        Integer roomId = students.getStudentById(studentId).getRoomId();
        if (roomId == null) throw new com.HostelManagementSystem.exception.ResourceNotFoundException("Student has no assigned room");
        return rooms.getRoomById(roomId);
    }

    @GetMapping("/fees")
    public Page<Fee> fees(@PathVariable int studentId, @RequestParam(defaultValue="0") int page,
                          @RequestParam(defaultValue="20") int size) {
        students.getStudentById(studentId);
        return fees.forStudent(studentId, PageParameters.of(page, size));
    }

    @GetMapping("/payments")
    public Page<FeePayment> payments(@PathVariable int studentId, @RequestParam(defaultValue="0") int page,
                                    @RequestParam(defaultValue="20") int size) {
        return fees.paymentsForStudent(studentId, PageParameters.of(page, size));
    }

    @PostMapping("/maintenance")
    @ResponseStatus(HttpStatus.CREATED)
    public MaintenanceRequest createMaintenance(@PathVariable int studentId, @RequestBody MaintenanceInput input) {
        return maintenance.create(new CreateMaintenance(studentId, input.description()));
    }

    @GetMapping("/maintenance")
    public Page<MaintenanceRequest> maintenance(@PathVariable int studentId, @RequestParam(defaultValue="0") int page,
                                                @RequestParam(defaultValue="20") int size) {
        students.getStudentById(studentId);
        return maintenance.list(studentId, PageParameters.of(page, size));
    }

    @PostMapping("/leaves")
    @ResponseStatus(HttpStatus.CREATED)
    public LeaveRequest createLeave(@PathVariable int studentId, @RequestBody LeaveInput input) {
        return leaves.create(new CreateLeave(studentId, input.startDate(), input.endDate(), input.reason()));
    }

    @GetMapping("/leaves")
    public Page<LeaveRequest> leaves(@PathVariable int studentId, @RequestParam(defaultValue="0") int page,
                                     @RequestParam(defaultValue="20") int size) {
        students.getStudentById(studentId);
        return leaves.list(studentId, PageParameters.of(page, size));
    }

    @GetMapping("/room-history")
    public Page<AllocationHistory> history(@PathVariable int studentId, @RequestParam(defaultValue="0") int page,
                                          @RequestParam(defaultValue="20") int size) {
        students.getStudentById(studentId);
        return history.forStudent(studentId, PageParameters.of(page, size));
    }
}
