package com.flashsale.booking.service.impl;

import com.flashsale.booking.client.EventServiceClient;
import com.flashsale.booking.client.InventoryServiceClient;
import com.flashsale.booking.client.dto.EventResponseDto;
import com.flashsale.booking.client.dto.InventoryReservationRequestDto;
import com.flashsale.booking.client.dto.ReservationResponseDto;
import com.flashsale.booking.client.dto.TicketTypeResponseDto;
import com.flashsale.booking.dto.BookingRequestDto;
import com.flashsale.booking.dto.BookingResponseDto;
import com.flashsale.booking.entity.Booking;
import com.flashsale.booking.enums.BookingStatus;
import com.flashsale.booking.enums.ReservationStatus;
import com.flashsale.booking.mapper.BookingMapper;
import com.flashsale.booking.repository.BookingRepository;
import com.flashsale.booking.service.BookingService;
import feign.FeignException;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class BookingServiceImpl implements BookingService {

    private final BookingRepository bookingRepository;
    private final BookingMapper bookingMapper;

    private final EventServiceClient eventServiceClient;
    private final InventoryServiceClient inventoryServiceClient;

    @Override
    public BookingResponseDto createBooking(BookingRequestDto request) {

        // 1. Fetch event details
        EventResponseDto event =eventServiceClient.getEvent(request.getEventId());

        // 2. Validate event
        if (!"PUBLISHED".equalsIgnoreCase(event.getStatus())) {
            throw new IllegalStateException("Event is not available for booking");
        }

        if (event.getStartsAt() == null || !event.getStartsAt().isAfter(Instant.now())) {
            throw new IllegalStateException("Event has already started");
        }

        // 3. Fetch ticket type details
        TicketTypeResponseDto ticketType =eventServiceClient.getTicketType(request.getTicketTypeId());

        // 4. Validate ticket belongs to requested event
        if (ticketType.getEventId() == null ||
                !request.getEventId().equals(ticketType.getEventId())) {

            throw new IllegalArgumentException(
                    "Ticket type does not belong to this event"
            );
        }

        if (ticketType.getPrice() == null ||
                ticketType.getPrice().compareTo(BigDecimal.ZERO) < 0 ||
                ticketType.getCurrency() == null ||
                ticketType.getCurrency().isBlank()) {

            throw new IllegalStateException(
                    "Invalid ticket pricing information"
            );
        }

        // 5. Calculate booking amount using server-side price
        BigDecimal unitPrice = ticketType.getPrice();

        BigDecimal totalAmount = unitPrice.multiply(BigDecimal.valueOf(request.getQuantity()));

        // 6. Create booking
        Booking booking = bookingMapper.toBooking(request);

        booking.setUnitPrice(unitPrice);
        booking.setTotalAmount(totalAmount);
        booking.setCurrency(ticketType.getCurrency());
        booking.setStatus(BookingStatus.PENDING);

        // Save first so that Booking ID is generated
        booking = bookingRepository.saveAndFlush(booking);

        // 7. Prepare inventory reservation request
        InventoryReservationRequestDto reservationRequest =new InventoryReservationRequestDto();

        reservationRequest.setBookingId(booking.getId());
        reservationRequest.setTicketTypeId(booking.getTicketTypeId());
        reservationRequest.setQuantity(booking.getQuantity());

        try {

            // 8. Reserve tickets through Inventory Service
            ReservationResponseDto reservation =inventoryServiceClient.reserveTickets(reservationRequest);

            if (!booking.getId().equals(reservation.getBookingId())
                    || reservation.getStatus() != ReservationStatus.RESERVED) {
                throw new IllegalStateException(
                        "Inventory reservation was not confirmed"
                );
            }

            // 9. Update booking status
            booking.setStatus(BookingStatus.RESERVED);

            booking = bookingRepository.save(booking);

            return bookingMapper.toResponseDto(booking);

        } catch (FeignException exception) {

            /*
             * A 4xx response indicates a definite client/request rejection.
             * For server errors and network timeouts, the inventory operation
             * might have succeeded even if we didn't receive its response.
             */

            if (exception.status() >= 400 && exception.status() < 500) {

                booking.setStatus(BookingStatus.FAILED);
                booking.setFailureReason("Inventory reservation rejected");

                booking = bookingRepository.save(booking);

            }

            return bookingMapper.toResponseDto(booking);
        }
    }

    @Override
    public BookingResponseDto getBooking(UUID bookingId) {

        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() ->
                        new EntityNotFoundException("Booking not found"));

        return bookingMapper.toResponseDto(booking);
    }

    @Override
    public List<BookingResponseDto> getAllBookings() {

        return bookingRepository.findAll()
                .stream()
                .map(bookingMapper::toResponseDto)
                .toList();
    }

    @Override
    public List<BookingResponseDto> getBookingsByEvent(UUID eventId) {

        return bookingRepository.findByEventId(eventId)
                .stream()
                .map(bookingMapper::toResponseDto)
                .toList();
    }
}