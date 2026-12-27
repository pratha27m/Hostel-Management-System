package com.HostelManagementSystem.dto;

public record AdminProfileRequest(String fullName, String email, String department) {
    public AdminProfileRequest {
        fullName = required(fullName, "Full name", 120);
        department = required(department, "Department", 120);
        email = required(email, "Email", 255);
        if (!email.matches("^[^ @]+@[^ @]+[.][^ @]+$"))
            throw new IllegalArgumentException("A valid email is required");
    }

    private static String required(String value, String label, int max) {
        if (value == null || value.isBlank() || value.length() > max)
            throw new IllegalArgumentException(label + " is required and must be at most " + max + " characters");
        return value.trim();
    }
}
