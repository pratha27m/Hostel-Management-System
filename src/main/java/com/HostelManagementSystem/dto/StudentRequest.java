package com.HostelManagementSystem.dto;

public record StudentRequest(String name, String email) {
    public StudentRequest {
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Name is required");
        if (email == null || !email.trim().matches("^[^ @]+@[^ @]+[.][^ @]+$"))
            throw new IllegalArgumentException("A valid email is required");
        name = name.trim();
        email = email.trim();
    }
}
