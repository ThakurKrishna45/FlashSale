package com.flashsale.booking.service;

import com.flashsale.booking.client.dto.ReservationResponseDto;
import com.flashsale.booking.dto.BookingRequestDto;
import com.flashsale.booking.dto.BookingResponseDto;

import java.util.List;
import java.util.UUID;

public interface BookingService {

    BookingResponseDto createBooking(BookingRequestDto request);

    BookingResponseDto getBooking(UUID bookingId);

    List<BookingResponseDto> getAllBookings();

    List<BookingResponseDto> getBookingsByEvent(UUID eventId);

    void reconcileBooking(UUID bookingId);
}