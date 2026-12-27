package com.HostelManagementSystem.service;

import com.HostelManagementSystem.exception.StudentNotFoundException;
import com.HostelManagementSystem.repository.StudentRepository;
import org.springframework.stereotype.Component;

@Component
public class StudentLookup {
    private final StudentRepository students;
    public StudentLookup(StudentRepository students) { this.students = students; }
    public void requireStudent(int id) {
        if (!students.existsById(id)) throw new StudentNotFoundException("Student not found");
    }
}
