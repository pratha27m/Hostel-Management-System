package com.HostelManagementSystem.repository;

import com.HostelManagementSystem.entity.Room;
import com.HostelManagementSystem.dto.RoomSummary;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.Optional;

public interface RoomRepository extends JpaRepository<Room, Integer> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select r from Room r where r.id = :id")
    Optional<Room> findForUpdate(@Param("id") int id);
    boolean existsByRoomNumber(int roomNumber);

    String SUMMARY = "select new com.HostelManagementSystem.dto.RoomSummary(r.id, r.roomNumber, r.capacity, count(s.id)) "
            + "from Room r left join r.students s ";
    String GROUP = " group by r.id, r.roomNumber, r.capacity";

    @Query(SUMMARY + GROUP + " order by r.roomNumber")
    java.util.List<RoomSummary> findSummaries();

    @Query(SUMMARY + " where r.id = :id" + GROUP)
    Optional<RoomSummary> findSummary(@Param("id") int id);

    @Query(value = SUMMARY + GROUP + " having count(s.id) < r.capacity order by r.roomNumber",
           countQuery = "select count(r) from Room r where (select count(s.id) from Student s where s.room = r) < r.capacity")
    Page<RoomSummary> findAvailable(Pageable pageable);

    @Query("select coalesce(sum(r.capacity), 0) from Room r")
    long totalCapacity();
}
