package com.HostelManagementSystem.service;

import com.HostelManagementSystem.dto.RoomRequest;
import com.HostelManagementSystem.dto.StudentRequest;
import com.HostelManagementSystem.exception.RoomFullException;
import com.HostelManagementSystem.exception.RoomNotEmptyException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;
import static org.junit.jupiter.api.Assertions.*;

@org.springframework.test.context.TestExecutionListeners({
    org.springframework.test.context.support.DependencyInjectionTestExecutionListener.class,
    org.springframework.test.context.transaction.TransactionalTestExecutionListener.class
})
@SpringBootTest
@Transactional
class StudentServiceTest {
    @Autowired private StudentService students;
    @Autowired private RoomService rooms;

    @Test
    void transferUpdatesBothRooms() {
        int first = rooms.createRoom(new RoomRequest(101, 2)).getId();
        int second = rooms.createRoom(new RoomRequest(102, 2)).getId();
        int student = students.addStudent(new StudentRequest("Anita", "anita@example.com")).getId();
        students.assignStudentToRoom(student, first);
        students.assignStudentToRoom(student, second);
        assertEquals(0, rooms.getRoomById(first).getCurrentOccupancy());
        assertEquals(1, rooms.getRoomById(second).getCurrentOccupancy());
        assertEquals(second, students.getStudentById(student).getRoomId());
    }

    @Test
    void fullRoomRejectsAnotherStudent() {
        int room = rooms.createRoom(new RoomRequest(103, 1)).getId();
        int first = students.addStudent(new StudentRequest("A", "a@example.com")).getId();
        int second = students.addStudent(new StudentRequest("B", "b@example.com")).getId();
        students.assignStudentToRoom(first, room);
        assertThrows(RoomFullException.class, () -> students.assignStudentToRoom(second, room));
        assertNull(students.getStudentById(second).getRoomId());
    }

    @Test
    void sameRoomAssignmentAndVacating() {
        int room = rooms.createRoom(new RoomRequest(104, 1)).getId();
        int student = students.addStudent(new StudentRequest("C", "c@example.com")).getId();
        students.assignStudentToRoom(student, room);
        students.assignStudentToRoom(student, room);
        assertEquals(1, rooms.getRoomById(room).getCurrentOccupancy());
        assertThrows(RoomNotEmptyException.class, () -> rooms.deleteRoom(room));
        students.vacateRoom(student);
        assertEquals(0, rooms.getRoomById(room).getCurrentOccupancy());
        rooms.deleteRoom(room);
    }
    @Test
    void summariesAndSearchReflectAssignments() {
        int room = rooms.createRoom(new RoomRequest(201, 2)).getId();
        int student = students.addStudent(new StudentRequest("Meera", "meera@example.com")).getId();
        students.assignStudentToRoom(student, room);
        assertEquals(1, rooms.getRoomById(room).getStudentCount());
        assertTrue(rooms.getAllRooms().stream().anyMatch(r -> r.getId() == room));
        var available = rooms.getAvailableRooms(org.springframework.data.domain.PageRequest.of(0, 20));
        assertTrue(available.getContent().stream().anyMatch(r -> r.getId() == room));
        var found = students.searchStudents("meera", org.springframework.data.domain.PageRequest.of(0, 20));
        assertEquals(1, found.getTotalElements());
        assertEquals(1, rooms.getOccupancySummary().assignedStudents());
        assertEquals(1, rooms.getOccupancySummary().availableBeds());
    }
}
