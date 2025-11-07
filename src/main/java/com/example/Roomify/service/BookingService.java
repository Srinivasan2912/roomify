package com.example.Roomify.service;

import com.example.Roomify.dto.BookingRequestDto;
import com.example.Roomify.dto.BookingResponseDto;
import com.example.Roomify.dto.CustomerDto;
import com.example.Roomify.dto.RoomDto;
import com.example.Roomify.model.*;
import com.example.Roomify.repository.BookingRepository;
import com.example.Roomify.repository.CustomerInfoRepository;
import com.example.Roomify.repository.RoomRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class BookingService {

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private RoomRepository roomRepository;

    @Autowired
    private CustomerInfoRepository customerInfoRepository;

    // UPDATED: Return List of DTO
    public List<BookingResponseDto> getAllBookings() {
        return bookingRepository.findAll().stream()
                .map(this::convertToDto) // Convert each booking to DTO
                .collect(Collectors.toList());
    }

    // UPDATED: Return List of DTO
    public List<BookingResponseDto> getBookingsForCustomer(String username) {
        CustomerInfo customer = customerInfoRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Customer not found"));
        return bookingRepository.findByCustomerInfo(customer).stream()
                .map(this::convertToDto) // Convert each booking to DTO
                .collect(Collectors.toList());
    }

    public Booking createBooking(BookingRequestDto request, String username) {
        CustomerInfo customer = customerInfoRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Customer not found"));
        Room room = roomRepository.findById(request.getRoomId())
                .orElseThrow(() -> new RuntimeException("Room not found"));

        if (!room.isAvailable()) {
            throw new RuntimeException("Room is not available for booking");
        }

        // Basic check for date conflicts (a real system would be more complex)
        // This is a simplified check. A proper system would check for overlapping dates.

        LocalDate checkIn = LocalDate.parse(request.getCheckInDate());
        LocalDate checkOut = LocalDate.parse(request.getCheckOutDate());

        if (checkIn.isAfter(checkOut) || checkIn.isEqual(checkOut) || checkIn.isBefore(LocalDate.now())) {
            throw new RuntimeException("Invalid check-in or check-out dates");
        }

        long a = ChronoUnit.DAYS.between(checkIn, checkOut);
        int numberOfDays = (int) a;
        if(numberOfDays <= 0) numberOfDays = 1;

        double totalPrice = room.getPricePerDay() * numberOfDays;

        Booking booking = new Booking();
        booking.setCustomerInfo(customer);
        booking.setRoom(room);
        booking.setCheckInDate(checkIn);
        booking.setCheckOutDate(checkOut);
        booking.setAdultCount(request.getAdultCount());
        booking.setChildCount(request.getChildCount());
        booking.setTotalPrice(totalPrice);
        booking.setStatus(BookingStatus.CONFIRMED);

        // Mark room as unavailable (simplified)
        // In a real system, you'd manage availability based on booking dates
        room.setAvailable(false);
        roomRepository.save(room);

        return bookingRepository.save(booking);
    }

    public Booking cancelBooking(Long bookingId, String username) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new RuntimeException("Booking not found"));
        CustomerInfo customer = customerInfoRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Customer not found"));

        // Ensure the customer owns this booking
        if (!booking.getCustomerInfo().getId().equals(customer.getId())) {
            throw new RuntimeException("You are not authorized to cancel this booking");
        }

        if (booking.getStatus() == BookingStatus.CANCELLED) {
            throw new RuntimeException("Booking is already cancelled");
        }

        booking.setStatus(BookingStatus.CANCELLED);

        // Make room available again
        Room room = booking.getRoom();
        room.setAvailable(true);
        roomRepository.save(room);

        return bookingRepository.save(booking);
    }

    public Booking adminCancelBooking(Long bookingId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new RuntimeException("Booking not found"));

        if (booking.getStatus() == BookingStatus.CANCELLED) {
            throw new RuntimeException("Booking is already cancelled");
        }

        booking.setStatus(BookingStatus.CANCELLED);

        // Make room available again
        Room room = booking.getRoom();
        room.setAvailable(true);
        roomRepository.save(room);

        return bookingRepository.save(booking);
    }

    // NEW HELPER METHOD: Converts Entity to DTO
    private BookingResponseDto convertToDto(Booking booking) {
        BookingResponseDto dto = new BookingResponseDto();
        dto.setId(booking.getId());
        dto.setCheckInDate(booking.getCheckInDate());
        dto.setCheckOutDate(booking.getCheckOutDate());
        dto.setTotalPrice(booking.getTotalPrice());
        dto.setStatus(booking.getStatus());

        // Map Room to RoomDto
        RoomDto roomDto = new RoomDto();
        roomDto.setId(booking.getRoom().getId());
        roomDto.setRoomNo(booking.getRoom().getRoomNo());
        roomDto.setRoomType(booking.getRoom().getRoomType().name());
        dto.setRoom(roomDto);

        // Map CustomerInfo to CustomerDto
        CustomerDto customerDto = new CustomerDto();
        customerDto.setUsername(booking.getCustomerInfo().getUsername());
        customerDto.setCustomerId(booking.getCustomerInfo().getCustomerId());
        customerDto.setPhoneNo(booking.getCustomerInfo().getPhoneNo());
        dto.setCustomerInfo(customerDto);

        return dto;
    }
}