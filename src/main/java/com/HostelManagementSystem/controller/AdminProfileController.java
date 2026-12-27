package com.HostelManagementSystem.controller;

import com.HostelManagementSystem.dto.AdminProfileRequest;
import com.HostelManagementSystem.entity.AdminProfile;
import com.HostelManagementSystem.service.AdminProfileService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/profiles")
public class AdminProfileController {
    private final AdminProfileService profiles;

    public AdminProfileController(AdminProfileService profiles) { this.profiles = profiles; }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AdminProfile create(@RequestBody AdminProfileRequest request) { return profiles.create(request); }

    @GetMapping("/{id}")
    public AdminProfile get(@PathVariable long id) { return profiles.get(id); }

    @PutMapping("/{id}")
    public AdminProfile update(@PathVariable long id, @RequestBody AdminProfileRequest request) {
        return profiles.update(id, request);
    }
}
