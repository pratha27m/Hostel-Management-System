package com.HostelManagementSystem.service;

import com.HostelManagementSystem.dto.StudentDTO;
import com.HostelManagementSystem.dto.StudentRequest;
import com.HostelManagementSystem.entity.Room;
import com.HostelManagementSystem.entity.Student;
import com.HostelManagementSystem.exception.RoomFullException;
import com.HostelManagementSystem.exception.RoomNotFoundException;
import com.HostelManagementSystem.exception.StudentNotFoundException;
import com.HostelManagementSystem.repository.RoomRepository;
import com.HostelManagementSystem.repository.StudentRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class StudentService {
    private final StudentRepository students;
    private final RoomRepository rooms;
    private final AllocationHistoryService history;

    public StudentService(StudentRepository students, RoomRepository rooms, AllocationHistoryService history) {
        this.students = students;
        this.rooms = rooms;
        this.history = history;
    }

    @Transactional
    public StudentDTO addStudent(StudentRequest request) {
        Student student = new Student();
        student.setName(request.name());
        student.setEmail(request.email());
        return convertToDTO(students.save(student));
    }

    @Transactional
    public StudentDTO updateStudent(int id, StudentRequest request) {
        Student student = lockStudent(id);
        student.setName(request.name());
        student.setEmail(request.email());
        return convertToDTO(student);
    }

    @Transactional(readOnly = true)
    public Page<StudentDTO> listStudents(Pageable pageable) {
        return students.findAll(pageable).map(this::convertToDTO);
    }

    @Transactional(readOnly = true)
    public Page<StudentDTO> searchStudents(String query, Pageable pageable) {
        if (query == null || query.isBlank()) return listStudents(pageable);
        String term = query.trim();
        if (term.length() > 100) throw new IllegalArgumentException("Search term is too long");
        return students.findByNameContainingIgnoreCaseOrEmailContainingIgnoreCase(term, term, pageable)
                .map(this::convertToDTO);
    }

    @Transactional(readOnly = true)
    public StudentDTO getStudentById(int id) {
        return convertToDTO(students.findById(id).orElseThrow(() -> new StudentNotFoundException("Student not found")));
    }

    @Transactional
    public StudentDTO assignStudentToRoom(int studentId, int roomId) {
        Student student = lockStudent(studentId);
        Integer previousId = student.getRoom() == null ? null : student.getRoom().getId();
        if (previousId != null && previousId == roomId) return convertToDTO(student);
        // Lock rooms in ID order for transfers.
        Room first = lockRoom(previousId == null ? roomId : Math.min(previousId, roomId));
        Room second = previousId == null || previousId == roomId ? first : lockRoom(Math.max(previousId, roomId));
        Room destination = first.getId() == roomId ? first : second;
        Room previous = previousId == null ? null : (first.getId() == previousId ? first : second);
        long occupied = students.countByRoomId(roomId);
        if (occupied >= destination.getCapacity()) throw new RoomFullException("Room is full");
        student.setRoom(destination);
        students.saveAndFlush(student);
        destination.setCurrentOccupancy(Math.toIntExact(occupied + 1));
        if (previous != null) previous.setCurrentOccupancy(Math.toIntExact(students.countByRoomId(previousId)));
        history.record(studentId, previousId, roomId);
        return convertToDTO(student);
    }

    @Transactional
    public StudentDTO vacateRoom(int studentId) {
        Student student = lockStudent(studentId);
        if (student.getRoom() != null) {
            int roomId = student.getRoom().getId();
            Room room = lockRoom(roomId);
            student.setRoom(null);
            students.saveAndFlush(student);
            room.setCurrentOccupancy(Math.toIntExact(students.countByRoomId(roomId)));
            history.record(studentId, roomId, null);
        }
        return convertToDTO(student);
    }

    @Transactional
    public void deleteStudent(int id) {
        Student student = lockStudent(id);
        if (student.getRoom() != null) {
            int roomId = student.getRoom().getId();
            Room room = lockRoom(roomId);
            history.record(id, roomId, null);
            students.delete(student);
            students.flush();
            room.setCurrentOccupancy(Math.toIntExact(students.countByRoomId(roomId)));
        } else {
            students.delete(student);
        }
    }

    private Student lockStudent(int id) {
        return students.findForUpdate(id).orElseThrow(() -> new StudentNotFoundException("Student not found"));
    }

    private Room lockRoom(int id) {
        return rooms.findForUpdate(id).orElseThrow(() -> new RoomNotFoundException("Room not found"));
    }

    public StudentDTO convertToDTO(Student student) {
        StudentDTO dto = new StudentDTO();
        dto.setId(student.getId());
        dto.setName(student.getName());
        dto.setEmail(student.getEmail());
        if (student.getRoom() != null) dto.setRoomId(student.getRoom().getId());
        return dto;
    }
}
