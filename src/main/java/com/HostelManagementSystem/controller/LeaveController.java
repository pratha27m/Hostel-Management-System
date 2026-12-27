package com.HostelManagementSystem.controller;

import com.HostelManagementSystem.dto.ModuleRequests.CreateLeave;
import com.HostelManagementSystem.dto.ModuleRequests.DecideLeave;
import com.HostelManagementSystem.entity.LeaveRequest;
import com.HostelManagementSystem.service.LeaveService;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping({"/api/leaves", "/api/admin/leaves"})
public class LeaveController {
    private final LeaveService service;
    public LeaveController(LeaveService service) { this.service = service; }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public LeaveRequest create(@RequestBody CreateLeave request) { return service.create(request); }

    @PatchMapping("/{id}/decision")
    public LeaveRequest decide(@PathVariable long id, @RequestBody DecideLeave request) {
        return service.decide(id, request);
    }

    @GetMapping
    public Page<LeaveRequest> list(@RequestParam(required=false) Integer studentId,
            @RequestParam(defaultValue="0") int page, @RequestParam(defaultValue="20") int size) {
        return service.list(studentId, PageParameters.of(page, size));
    }
}
