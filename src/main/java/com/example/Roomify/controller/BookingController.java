package com.example.Roomify.controller;

import com.example.Roomify.dto.BookingRequestDto;
import com.example.Roomify.dto.BookingResponseDto; // IMPORT DTO
import com.example.Roomify.model.Booking;
import com.example.Roomify.service.BookingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class BookingController {

    @Autowired
    private BookingService bookingService;

    // --- Customer/Admin Endpoints ---

    @PostMapping("/api/bookings/book")
    public ResponseEntity<?> createBooking(@RequestBody BookingRequestDto request, Authentication authentication) {
        try {
            String username = authentication.getName();
            Booking booking = bookingService.createBooking(request, username);
            return ResponseEntity.status(HttpStatus.CREATED).body(booking);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    @GetMapping("/api/bookings/my-bookings")
    public ResponseEntity<?> getMyBookings(Authentication authentication) {
        try {
            String username = authentication.getName();
            // UPDATED: This now returns List<BookingResponseDto>
            List<BookingResponseDto> bookings = bookingService.getBookingsForCustomer(username);
            return ResponseEntity.ok(bookings);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    @PatchMapping("/api/bookings/cancel/{id}")
    public ResponseEntity<?> cancelMyBooking(@PathVariable Long id, Authentication authentication) {
        try {
            String username = authentication.getName();
            Booking booking = bookingService.cancelBooking(id, username);
            return ResponseEntity.ok(booking);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    // --- Admin Only Endpoints ---

    @GetMapping("/api/admin/bookings/all")
    // UPDATED: This now returns List<BookingResponseDto>
    public List<BookingResponseDto> getAllBookings() {
        return bookingService.getAllBookings();
    }

    @PatchMapping("/api/admin/bookings/cancel/{id}")
    public ResponseEntity<?> adminCancelBooking(@PathVariable Long id) {
        try {
            Booking booking = bookingService.adminCancelBooking(id);
            return ResponseEntity.ok(booking);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }
}