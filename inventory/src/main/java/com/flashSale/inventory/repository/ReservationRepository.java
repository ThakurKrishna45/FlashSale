package com.flashSale.inventory.repository;

import com.flashSale.inventory.entity.Reservation;
import com.flashSale.inventory.entity.ReservationStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;


import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;

public interface ReservationRepository
        extends JpaRepository<Reservation, UUID> {

    Optional<Reservation> findByBookingId(UUID bookingId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT r FROM Reservation r
        WHERE r.bookingId = :bookingId
    """)
    Optional<Reservation> findByBookingIdForUpdate(
            @Param("bookingId") UUID bookingId
    );

    List<Reservation> findByStatusAndExpiresAtBefore(
            ReservationStatus status,
            Instant expiresAt
    );

    List<Reservation> findByTicketTypeId(UUID ticketTypeId);
}

