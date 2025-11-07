package com.example.Roomify.service;

import com.example.Roomify.model.Room;
import com.example.Roomify.repository.RoomRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RoomService {

    @Autowired
    private RoomRepository roomRepository;

    public List<Room> getAllRooms() {
        return roomRepository.findAll();
    }

    public Room addRoom(Room room) {
        if (roomRepository.findByRoomNo(room.getRoomNo()).isPresent()) {
            throw new RuntimeException("Room with number " + room.getRoomNo() + " already exists.");
        }
        return roomRepository.save(room);
    }

    public void deleteRoom(Long id) {
        roomRepository.deleteById(id);
    }

    public Room updateRoom(Long id, Room roomDetails) {
        Room room = roomRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Room not found"));

        room.setRoomNo(roomDetails.getRoomNo());
        room.setRoomType(roomDetails.getRoomType());
        room.setPricePerDay(roomDetails.getPricePerDay());
        room.setPhotoUrl(roomDetails.getPhotoUrl());
        room.setAvailable(roomDetails.isAvailable());

        return roomRepository.save(room);
    }

    public Room getRoomById(Long id) {
        return roomRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Room not found"));
    }
}