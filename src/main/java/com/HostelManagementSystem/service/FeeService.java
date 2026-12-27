package com.HostelManagementSystem.service;

import com.HostelManagementSystem.dto.ModuleRequests.CreateFee;
import com.HostelManagementSystem.dto.ModuleRequests.Payment;
import com.HostelManagementSystem.entity.Fee;
import com.HostelManagementSystem.entity.FeePayment;
import com.HostelManagementSystem.exception.ResourceNotFoundException;
import com.HostelManagementSystem.exception.StudentNotFoundException;
import com.HostelManagementSystem.repository.FeeRepository;
import com.HostelManagementSystem.repository.FeePaymentRepository;
import com.HostelManagementSystem.repository.StudentRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.Instant;

@Service
public class FeeService {
    private final FeeRepository fees;
    private final FeePaymentRepository payments;
    private final StudentRepository students;

    public FeeService(FeeRepository fees, FeePaymentRepository payments, StudentRepository students) {
        this.fees = fees;
        this.payments = payments;
        this.students = students;
    }

    @Transactional
    public Fee create(CreateFee request) {
        students.findForUpdate(request.studentId()).orElseThrow(() -> new StudentNotFoundException("Student not found"));
        if (fees.existsByStudentIdAndBillingMonth(request.studentId(), request.billingMonth()))
            throw new IllegalArgumentException("Fee already exists for this student and month");
        Fee fee = new Fee();
        fee.setStudentId(request.studentId());
        fee.setBillingMonth(request.billingMonth());
        fee.setAmount(request.amount());
        fee.setPaidAmount(BigDecimal.ZERO);
        return fees.save(fee);
    }

    @Transactional
    public Fee recordPayment(long id, Payment request) {
        Fee fee = fees.findForUpdate(id).orElseThrow(() -> new ResourceNotFoundException("Fee not found"));
        BigDecimal total = fee.getPaidAmount().add(request.amount());
        if (total.compareTo(fee.getAmount()) > 0)
            throw new IllegalArgumentException("Payment exceeds outstanding amount");
        FeePayment payment = new FeePayment();
        payment.setFeeId(id);
        payment.setAmount(request.amount());
        payment.setPaidAt(Instant.now());
        payments.save(payment);
        fee.setPaidAmount(total);
        return fee;
    }

    @Transactional(readOnly = true)
    public Fee get(long id) {
        return fees.findById(id).orElseThrow(() -> new ResourceNotFoundException("Fee not found"));
    }

    @Transactional(readOnly = true)
    public Page<Fee> outstanding(Pageable pageable) { return fees.findOutstanding(pageable); }

    @Transactional(readOnly = true)
    public Page<Fee> forStudent(int id, Pageable pageable) { return fees.findByStudentId(id, pageable); }

    @Transactional(readOnly = true)
    public Page<FeePayment> paymentsForStudent(int studentId, Pageable pageable) {
        if (!students.existsById(studentId)) throw new StudentNotFoundException("Student not found");
        return payments.findForStudent(studentId, pageable);
    }

    @Transactional(readOnly = true)
    public Page<FeePayment> payments(long id, Pageable pageable) {
        if (!fees.existsById(id)) throw new ResourceNotFoundException("Fee not found");
        return payments.findByFeeIdOrderByIdDesc(id, pageable);
    }
}
