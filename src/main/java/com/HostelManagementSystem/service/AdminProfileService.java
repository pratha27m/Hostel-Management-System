package com.HostelManagementSystem.service;

import com.HostelManagementSystem.dto.AdminProfileRequest;
import com.HostelManagementSystem.entity.AdminProfile;
import com.HostelManagementSystem.exception.ResourceNotFoundException;
import com.HostelManagementSystem.repository.AdminProfileRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Instant;

@Service
public class AdminProfileService {
    private final AdminProfileRepository profiles;

    public AdminProfileService(AdminProfileRepository profiles) { this.profiles = profiles; }

    @Transactional
    public AdminProfile create(AdminProfileRequest request) {
        AdminProfile profile = new AdminProfile();
        apply(profile, request);
        profile.setCreatedAt(Instant.now());
        return profiles.save(profile);
    }

    @Transactional(readOnly = true)
    public AdminProfile get(long id) {
        return profiles.findById(id).orElseThrow(() -> new ResourceNotFoundException("Admin profile not found"));
    }

    @Transactional
    public AdminProfile update(long id, AdminProfileRequest request) {
        AdminProfile profile = get(id);
        apply(profile, request);
        return profile;
    }

    private void apply(AdminProfile profile, AdminProfileRequest request) {
        profile.setFullName(request.fullName());
        profile.setEmail(request.email());
        profile.setDepartment(request.department());
    }
}
