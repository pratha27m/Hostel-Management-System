package com.HostelManagementSystem.service;

import com.HostelManagementSystem.dto.ModuleRequests.*;
import com.HostelManagementSystem.dto.RoomRequest;
import com.HostelManagementSystem.dto.StudentRequest;
import com.HostelManagementSystem.entity.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.PageRequest;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.test.context.TestExecutionListeners;
import org.springframework.test.context.support.DependencyInjectionTestExecutionListener;
import org.springframework.test.context.transaction.TransactionalTestExecutionListener;
import java.math.BigDecimal;
import java.time.LocalDate;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@TestExecutionListeners({DependencyInjectionTestExecutionListener.class, TransactionalTestExecutionListener.class})
@Transactional
class ModulesTest {
    @Autowired StudentService students;
    @Autowired RoomService rooms;
    @Autowired FeeService fees;
    @Autowired MaintenanceService maintenance;
    @Autowired LeaveService leaves;
    @Autowired AllocationHistoryService history;

    private int student() {
        return students.addStudent(new StudentRequest("Riya", "riya@example.com")).getId();
    }

    @Test
    void paymentsReduceOutstandingBalance() {
        int student = student();
        Fee fee = fees.create(new CreateFee(student, LocalDate.of(2026, 1, 1), new BigDecimal("1000.00")));
        fees.recordPayment(fee.getId(), new Payment(new BigDecimal("400.00")));
        assertEquals(1, fees.outstanding(PageRequest.of(0, 10)).getTotalElements());
        fees.recordPayment(fee.getId(), new Payment(new BigDecimal("600.00")));
        assertEquals(0, fees.outstanding(PageRequest.of(0, 10)).getTotalElements());
        assertEquals(2, fees.payments(fee.getId(), PageRequest.of(0, 10)).getTotalElements());
    }

    @Test
    void maintenanceAndLeaveDecisions() {
        int student = student();
        var request = maintenance.create(new CreateMaintenance(student, "Leaking tap"));
        assertEquals(MaintenanceStatus.OPEN, request.getStatus());
        maintenance.update(request.getId(), new UpdateMaintenance(MaintenanceStatus.RESOLVED, "Staff A"));
        assertEquals(MaintenanceStatus.RESOLVED, request.getStatus());
        var leave = leaves.create(new CreateLeave(student, LocalDate.of(2026, 2, 1),
                LocalDate.of(2026, 2, 3), "Family visit"));
        leaves.decide(leave.getId(), new DecideLeave(LeaveStatus.APPROVED));
        assertEquals(LeaveStatus.APPROVED, leave.getStatus());
    }

    @Test
    void historyRecordsTransfersAndVacancy() {
        int student = student();
        int first = rooms.createRoom(new RoomRequest(301, 2)).getId();
        int second = rooms.createRoom(new RoomRequest(302, 2)).getId();
        students.assignStudentToRoom(student, first);
        students.assignStudentToRoom(student, second);
        students.vacateRoom(student);
        var entries = history.forStudent(student, PageRequest.of(0, 10)).getContent();
        assertEquals(3, entries.size());
        assertEquals(AllocationAction.VACATED, entries.get(0).getAction());
        assertEquals(AllocationAction.TRANSFERRED, entries.get(1).getAction());
        assertEquals(AllocationAction.ASSIGNED, entries.get(2).getAction());
    }
}
