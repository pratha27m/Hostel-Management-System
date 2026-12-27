package com.HostelManagementSystem.controller;

import com.HostelManagementSystem.dto.StudentDTO;
import com.HostelManagementSystem.dto.StudentRequest;
import com.HostelManagementSystem.service.StudentService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping({"/students", "/api/students", "/api/admin/students"})
public class StudentController {
    private final StudentService service;
    public StudentController(StudentService service) { this.service = service; }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public StudentDTO addStudent(@RequestBody StudentRequest request) { return service.addStudent(request); }

    @GetMapping
    public Page<StudentDTO> listStudents(@RequestParam(defaultValue = "0") int page,
                                         @RequestParam(defaultValue = "20") int size,
                                         @RequestParam(required = false) String query) {
        if (page < 0 || size < 1 || size > 100) throw new IllegalArgumentException("Invalid page or size");
        return service.searchStudents(query, PageRequest.of(page, size));
    }

    @GetMapping("/{id}")
    public StudentDTO getStudentById(@PathVariable int id) { return service.getStudentById(id); }

    @PutMapping("/{id}")
    public StudentDTO updateStudent(@PathVariable int id, @RequestBody StudentRequest request) {
        return service.updateStudent(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteStudent(@PathVariable int id) { service.deleteStudent(id); }

    @PutMapping("/{studentId}/assign/{roomId}")
    public StudentDTO assignStudentToRoom(@PathVariable int studentId, @PathVariable int roomId) {
        return service.assignStudentToRoom(studentId, roomId);
    }

    @DeleteMapping("/{id}/room")
    public StudentDTO vacateRoom(@PathVariable int id) { return service.vacateRoom(id); }
}
