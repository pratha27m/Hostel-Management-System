package com.HostelManagementSystem.dto;

import com.HostelManagementSystem.entity.LeaveStatus;
import com.HostelManagementSystem.entity.MaintenanceStatus;
import java.math.BigDecimal;
import java.time.LocalDate;

public final class ModuleRequests {
    private ModuleRequests() {}

    public record CreateFee(int studentId, LocalDate billingMonth, BigDecimal amount) {
        public CreateFee {
            if (studentId <= 0 || billingMonth == null || billingMonth.getDayOfMonth() != 1)
                throw new IllegalArgumentException("Provide a student ID and the first day of the billing month");
            validateAmount(amount);
        }
    }

    public record Payment(BigDecimal amount) {
        public Payment { validateAmount(amount); }
    }

    public record CreateMaintenance(int studentId, String description) {
        public CreateMaintenance {
            if (studentId <= 0) throw new IllegalArgumentException("Student ID must be positive");
            description = requiredText(description, "Description", 1000);
        }
    }

    public record UpdateMaintenance(MaintenanceStatus status, String assignedStaff) {
        public UpdateMaintenance {
            if (status == null) throw new IllegalArgumentException("Status is required");
            if (assignedStaff != null && assignedStaff.length() > 255)
                throw new IllegalArgumentException("Staff name is too long");
        }
    }

    public record CreateLeave(int studentId, LocalDate startDate, LocalDate endDate, String reason) {
        public CreateLeave {
            if (studentId <= 0 || startDate == null || endDate == null || endDate.isBefore(startDate))
                throw new IllegalArgumentException("Provide a student ID and a valid date range");
            reason = requiredText(reason, "Reason", 1000);
        }
    }

    public record DecideLeave(LeaveStatus status) {
        public DecideLeave {
            if (status == null || status == LeaveStatus.PENDING)
                throw new IllegalArgumentException("Decision must be APPROVED or REJECTED");
        }
    }

    private static void validateAmount(BigDecimal amount) {
        if (amount == null || amount.signum() <= 0 || amount.stripTrailingZeros().scale() > 2
                || amount.compareTo(new BigDecimal("9999999999.99")) > 0)
            throw new IllegalArgumentException("Amount must be positive with at most two decimal places");
    }

    private static String requiredText(String value, String label, int max) {
        if (value == null || value.isBlank() || value.length() > max)
            throw new IllegalArgumentException(label + " is required and must be at most " + max + " characters");
        return value.trim();
    }
}
