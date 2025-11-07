package com.example.Roomify.service;

import com.example.Roomify.model.CustomerInfo;
import com.example.Roomify.model.Room;
import com.example.Roomify.model.RoomType;
import com.example.Roomify.repository.CustomerInfoRepository;
import com.example.Roomify.repository.RoomRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private CustomerInfoRepository customerInfoRepository;

    @Autowired
    private RoomRepository roomRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        // 1. Create default admin user
        if (customerInfoRepository.findByUsername("admin").isEmpty()) {
            CustomerInfo admin = new CustomerInfo();
            admin.setCustomerId("00000001");
            admin.setUsername("admin");
            admin.setPhoneNo("9876543210");
            admin.setEmailId("admin@roomify.com");
            admin.setPassword(passwordEncoder.encode("admin1234"));
            admin.setRoles("ROLE_ADMIN,ROLE_CUSTOMER"); // Admin is also a customer
            customerInfoRepository.save(admin);
        }

        // 2. Add default rooms
        if (roomRepository.count() == 0) {
            List<Room> defaultRooms = List.of(
                    createRoom("1001", RoomType.SINGLE, 100, "https://placehold.co/600x400/FBFBFB/333?text=Single+Room+1"),
                    createRoom("1002", RoomType.SINGLE, 110, "https://placehold.co/600x400/FBFBFB/333?text=Single+Room+2"),
                    createRoom("2001", RoomType.DOUBLE, 180, "https://placehold.co/600x400/EAEAEA/333?text=Double+Room+1"),
                    createRoom("2002", RoomType.DOUBLE, 190, "https://placehold.co/600x400/EAEAEA/333?text=Double+Room+2"),
                    createRoom("3001", RoomType.QUEEN, 240, "https://placehold.co/600x400/DCDCDC/333?text=Queen+Room+1"),
                    createRoom("3002", RoomType.QUEEN, 250, "https://placehold.co/600x400/DCDCDC/333?text=Queen+Room+2"),
                    createRoom("4001", RoomType.KING, 300, "https://placehold.co/600x400/CFCFCF/333?text=King+Room+1"),
                    createRoom("4002", RoomType.KING, 310, "https://placehold.co/600x400/CFCFCF/333?text=King+Room+2"),
                    createRoom("5001", RoomType.SUITE, 450, "https://placehold.co/600x400/BFBFBF/333?text=Suite+1"),
                    createRoom("5002", RoomType.SUITE, 475, "https://placehold.co/600x400/BFBFBF/333?text=Suite+2")
            );
            roomRepository.saveAll(defaultRooms);
        }
    }

    private Room createRoom(String roomNo, RoomType type, double price, String imgUrl) {
        Room room = new Room();
        room.setRoomNo(roomNo);
        room.setRoomType(type);
        room.setPricePerDay(price);
        room.setPhotoUrl(imgUrl);
        room.setAvailable(true);
        return room;
    }
}