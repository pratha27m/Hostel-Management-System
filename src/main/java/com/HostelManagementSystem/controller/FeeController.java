package com.HostelManagementSystem.controller;

import com.HostelManagementSystem.dto.ModuleRequests.CreateFee;
import com.HostelManagementSystem.dto.ModuleRequests.Payment;
import com.HostelManagementSystem.entity.Fee;
import com.HostelManagementSystem.entity.FeePayment;
import com.HostelManagementSystem.service.FeeService;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping({"/api/fees", "/api/admin/fees"})
public class FeeController {
    private final FeeService service;
    public FeeController(FeeService service) { this.service = service; }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Fee create(@RequestBody CreateFee request) { return service.create(request); }

    @GetMapping("/{id}")
    public Fee get(@PathVariable long id) { return service.get(id); }

    @PostMapping("/{id}/payments")
    public Fee pay(@PathVariable long id, @RequestBody Payment request) { return service.recordPayment(id, request); }

    @GetMapping("/{id}/payments")
    public Page<FeePayment> payments(@PathVariable long id, @RequestParam(defaultValue="0") int page,
                                      @RequestParam(defaultValue="20") int size) {
        return service.payments(id, PageParameters.of(page, size));
    }

    @GetMapping("/outstanding")
    public Page<Fee> outstanding(@RequestParam(defaultValue="0") int page, @RequestParam(defaultValue="20") int size) {
        return service.outstanding(PageParameters.of(page, size));
    }

    @GetMapping("/student/{studentId}")
    public Page<Fee> forStudent(@PathVariable int studentId, @RequestParam(defaultValue="0") int page,
                               @RequestParam(defaultValue="20") int size) {
        return service.forStudent(studentId, PageParameters.of(page, size));
    }
}
