package com.example.Roomify.controller;

import com.example.Roomify.model.Room;
import com.example.Roomify.service.RoomService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class RoomController {

    @Autowired
    private RoomService roomService;

    // Public endpoint to view all rooms
    @GetMapping("/api/rooms/all")
    public List<Room> getAllRooms() {
        return roomService.getAllRooms();
    }

    // --- Admin Only Endpoints ---

    @PostMapping("/api/admin/rooms")
    public Room addRoom(@Valid @RequestBody Room room) {
        return roomService.addRoom(room);
    }

    @GetMapping("/api/admin/rooms/{id}")
    public Room getRoomById(@PathVariable Long id) {
        return roomService.getRoomById(id);
    }

    @PutMapping("/api/admin/rooms/{id}")
    public Room updateRoom(@PathVariable Long id, @Valid @RequestBody Room roomDetails) {
        return roomService.updateRoom(id, roomDetails);
    }

    @DeleteMapping("/api/admin/rooms/{id}")
    public ResponseEntity<?> deleteRoom(@PathVariable Long id) {
        roomService.deleteRoom(id);
        return ResponseEntity.ok().body("Room deleted successfully");
    }
}