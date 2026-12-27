package com.HostelManagementSystem.controller;

import com.HostelManagementSystem.dto.ModuleRequests.CreateMaintenance;
import com.HostelManagementSystem.dto.ModuleRequests.UpdateMaintenance;
import com.HostelManagementSystem.entity.MaintenanceRequest;
import com.HostelManagementSystem.service.MaintenanceService;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping({"/api/maintenance", "/api/admin/maintenance"})
public class MaintenanceController {
    private final MaintenanceService service;
    public MaintenanceController(MaintenanceService service) { this.service = service; }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public MaintenanceRequest create(@RequestBody CreateMaintenance request) { return service.create(request); }

    @PatchMapping("/{id}")
    public MaintenanceRequest update(@PathVariable long id, @RequestBody UpdateMaintenance request) {
        return service.update(id, request);
    }

    @GetMapping
    public Page<MaintenanceRequest> list(@RequestParam(required=false) Integer studentId,
            @RequestParam(defaultValue="0") int page, @RequestParam(defaultValue="20") int size) {
        return service.list(studentId, PageParameters.of(page, size));
    }
}
