package com.flashSale.inventory.service.impl;

import com.flashSale.inventory.dto.InventoryResponseDto;
import com.flashSale.inventory.dto.ReservationRequestDto;
import com.flashSale.inventory.dto.ReservationResponseDto;
import com.flashSale.inventory.entity.Inventory;
import com.flashSale.inventory.entity.Reservation;
import com.flashSale.inventory.entity.ReservationStatus;
import com.flashSale.inventory.repository.InventoryRepository;
import com.flashSale.inventory.repository.ReservationRepository;
import com.flashSale.inventory.service.InventoryService;
import jakarta.persistence.EntityNotFoundException;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class InventoryServiceImpl implements InventoryService {

    private static final Duration RESERVATION_DURATION =
            Duration.ofMinutes(10);

    private final InventoryRepository inventoryRepository;
    private final ReservationRepository reservationRepository;

    @Override
    @Transactional
    public InventoryResponseDto initializeInventory(
            UUID ticketTypeId,
            Integer totalQuantity) {

        if (totalQuantity == null || totalQuantity <= 0) {
            throw new IllegalArgumentException(
                    "Total quantity must be greater than zero"
            );
        }

        if (inventoryRepository.existsById(ticketTypeId)) {
            throw new IllegalStateException(
                    "Inventory already exists for this ticket type"
            );
        }

        Inventory inventory = new Inventory();
        inventory.setTicketTypeId(ticketTypeId);
        inventory.setTotalQuantity(totalQuantity);
        inventory.setAvailableQuantity(totalQuantity);
        inventory.setReservedQuantity(0);
        inventory.setSoldQuantity(0);

        return mapInventory(inventoryRepository.save(inventory));
    }

    @Override
    @Transactional(readOnly = true)
    public InventoryResponseDto getInventory(UUID ticketTypeId) {

        Inventory inventory = inventoryRepository.findById(ticketTypeId)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Inventory not found for ticket type: " + ticketTypeId
                ));

        return mapInventory(inventory);
    }

    @Override
    @Transactional
    public ReservationResponseDto reserveTickets(
            ReservationRequestDto request) {

        UUID bookingId = request.getBookingId();
        UUID ticketTypeId = request.getTicketTypeId();
        Integer quantity = request.getQuantity();

        if (quantity == null || quantity <= 0) {
            throw new IllegalArgumentException(
                    "Quantity must be greater than zero"
            );
        }

        // Idempotency check
        var existingReservation =
                reservationRepository.findByBookingId(bookingId);

        if (existingReservation.isPresent()) {

            Reservation existing = existingReservation.get();

            if (!existing.getTicketTypeId().equals(ticketTypeId)
                    || !existing.getQuantity().equals(quantity)) {

                throw new IllegalStateException(
                        "Booking ID already exists with different details"
                );
            }

            return mapReservation(existing);
        }

        // Atomic stock update
        int updatedRows = inventoryRepository.reserveTickets(
                ticketTypeId,
                quantity
        );

        if (updatedRows == 0) {

            if (!inventoryRepository.existsById(ticketTypeId)) {
                throw new EntityNotFoundException(
                        "Inventory not found for ticket type: " + ticketTypeId
                );
            }

            throw new IllegalStateException(
                    "Insufficient ticket inventory"
            );
        }

        // Create reservation
        Reservation reservation = new Reservation();

        reservation.setBookingId(bookingId);
        reservation.setTicketTypeId(ticketTypeId);
        reservation.setQuantity(quantity);
        reservation.setStatus(ReservationStatus.RESERVED);
        reservation.setExpiresAt(
                Instant.now().plus(RESERVATION_DURATION)
        );

        Reservation savedReservation =
                reservationRepository.save(reservation);

        return mapReservation(savedReservation);
    }

    @Override
    @Transactional
    public ReservationResponseDto confirmReservation(UUID bookingId) {

        Reservation reservation = getReservationForUpdate(bookingId);

        if (reservation.getStatus() == ReservationStatus.CONFIRMED) {
            return mapReservation(reservation);
        }

        if (reservation.getStatus() != ReservationStatus.RESERVED) {
            throw new IllegalStateException(
                    "Only reserved tickets can be confirmed"
            );
        }

        int updatedRows = inventoryRepository.confirmTickets(
                reservation.getTicketTypeId(),
                reservation.getQuantity()
        );

        if (updatedRows == 0) {
            throw new IllegalStateException(
                    "Unable to confirm inventory"
            );
        }

        reservation.setStatus(ReservationStatus.CONFIRMED);

        return mapReservation(reservationRepository.save(reservation));
    }

    @Override
    @Transactional
    public ReservationResponseDto releaseReservation(UUID bookingId) {

        Reservation reservation = getReservationForUpdate(bookingId);

        if (reservation.getStatus() == ReservationStatus.RELEASED) {
            return mapReservation(reservation);
        }

        if (reservation.getStatus() != ReservationStatus.RESERVED) {
            throw new IllegalStateException(
                    "Only reserved tickets can be released"
            );
        }

        int updatedRows = inventoryRepository.releaseTickets(
                reservation.getTicketTypeId(),
                reservation.getQuantity()
        );

        if (updatedRows == 0) {
            throw new IllegalStateException(
                    "Unable to release inventory"
            );
        }

        reservation.setStatus(ReservationStatus.RELEASED);

        return mapReservation(reservationRepository.save(reservation));
    }

    private Reservation getReservationForUpdate(UUID bookingId) {

        return reservationRepository.findByBookingIdForUpdate(bookingId)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Reservation not found for booking: " + bookingId
                ));
    }

    private InventoryResponseDto mapInventory(Inventory inventory) {

        return InventoryResponseDto.builder()
                .ticketTypeId(inventory.getTicketTypeId())
                .totalQuantity(inventory.getTotalQuantity())
                .availableQuantity(inventory.getAvailableQuantity())
                .reservedQuantity(inventory.getReservedQuantity())
                .soldQuantity(inventory.getSoldQuantity())
                .build();
    }

    private ReservationResponseDto mapReservation(
            Reservation reservation) {

        return ReservationResponseDto.builder()
                .bookingId(reservation.getBookingId())
                .ticketTypeId(reservation.getTicketTypeId())
                .quantity(reservation.getQuantity())
                .status(reservation.getStatus())
                .expiresAt(reservation.getExpiresAt())
                .createdAt(reservation.getCreatedAt())
                .build();
    }
}
