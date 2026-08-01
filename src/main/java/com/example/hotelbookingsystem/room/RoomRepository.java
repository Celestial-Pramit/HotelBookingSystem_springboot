package com.example.hotelbookingsystem.room;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RoomRepository extends JpaRepository<Room, Integer> {

    // SELECT * FROM room ORDER BY room_number
    List<Room> findAllByOrderByRoomNumber();

    // SELECT COUNT(*) FROM room WHERE status = ?
    long countByStatus(String status);
}
