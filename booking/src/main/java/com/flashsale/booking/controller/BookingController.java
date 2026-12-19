package com.flashsale.booking.controller;

import com.flashsale.booking.dto.BookingRequestDto;
import com.flashsale.booking.dto.BookingResponseDto;
import com.flashsale.booking.service.BookingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/bookings")
@RequiredArgsConstructor
public class BookingController {

    private final BookingService bookingService;

    @PostMapping
    public ResponseEntity<BookingResponseDto> createBooking(@Valid @RequestBody BookingRequestDto request) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(bookingService.createBooking(request));
    }

    @GetMapping("/{bookingId}")
    public ResponseEntity<BookingResponseDto> getBooking(@PathVariable UUID bookingId) {
        return ResponseEntity.ok(
                bookingService.getBooking(bookingId));
    }

    @GetMapping
    public ResponseEntity<List<BookingResponseDto>> getAllBookings() {
        return ResponseEntity.ok(
                bookingService.getAllBookings());
    }

    @GetMapping("/event/{eventId}")
    public ResponseEntity<List<BookingResponseDto>> getBookingsByEvent(@PathVariable UUID eventId) {
        return ResponseEntity.ok(
                bookingService.getBookingsByEvent(eventId));
    }
}