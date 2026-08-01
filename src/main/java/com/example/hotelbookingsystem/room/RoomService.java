package com.example.hotelbookingsystem.room;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class RoomService {

    private final RoomRepository roomRepository;

    public List<Room> getAll() {
        return roomRepository.findAllByOrderByRoomNumber();
    }

    public List<Room> getAvailable() {
        return getAll().stream()
                .filter(room -> "AVAILABLE".equals(room.getStatus()))
                .toList();
    }

    public Room getById(int id) {
        return roomRepository.findById(id).orElse(null);
    }
}
