package com.HostelManagementSystem.controller;

import com.HostelManagementSystem.entity.AllocationHistory;
import com.HostelManagementSystem.service.AllocationHistoryService;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping({"/api/allocations/history", "/api/admin/allocations/history"})
public class AllocationHistoryController {
    private final AllocationHistoryService service;
    public AllocationHistoryController(AllocationHistoryService service) { this.service = service; }

    @GetMapping("/student/{studentId}")
    public Page<AllocationHistory> forStudent(@PathVariable int studentId,
            @RequestParam(defaultValue="0") int page, @RequestParam(defaultValue="20") int size) {
        return service.forStudent(studentId, PageParameters.of(page, size));
    }
}
