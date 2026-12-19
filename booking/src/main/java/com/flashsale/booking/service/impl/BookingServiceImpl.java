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
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Slf4j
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

            int status = exception.status();

            if (status == 400 || status == 404 ||
                    status == 409 || status == 422) {

                booking.setStatus(BookingStatus.FAILED);
                booking.setFailureReason("Inventory reservation rejected");
                booking = bookingRepository.save(booking);
            }
            log.error("Inventory reservation failed for bookingId: {}",
                    booking.getId(), exception);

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

    @Override
    @Transactional
    public void reconcileBooking(UUID bookingId) {

        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Booking not found: " + bookingId
                ));

        if (booking.getStatus() != BookingStatus.PENDING) {
            return;
        }

        ReservationResponseDto reservation =
                inventoryServiceClient.getReservation(bookingId);

        if (reservation == null ||
                !bookingId.equals(reservation.getBookingId())) {
            throw new IllegalStateException("Invalid inventory reservation response");
        }

        switch (reservation.getStatus()) {

            case RESERVED -> booking.setStatus(BookingStatus.RESERVED);

            case RELEASED -> {
                booking.setStatus(BookingStatus.FAILED);
                booking.setFailureReason("Inventory reservation was released or expired");
            }

            case CONFIRMED -> booking.setStatus(BookingStatus.CONFIRMED);
        }

        bookingRepository.save(booking);
    }
}