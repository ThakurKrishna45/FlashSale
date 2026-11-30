package com.flashSale.inventory.repository;

import com.flashSale.inventory.entity.Reservation;
import com.flashSale.inventory.entity.ReservationStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ReservationRepository extends JpaRepository<Reservation, UUID> {

    Optional<Reservation> findByBookingId(UUID bookingId);

    List<Reservation> findByStatusAndExpiresAtBefore(
            ReservationStatus status,
            java.time.Instant expiresAt
    );

    List<Reservation> findByTicketTypeId(UUID ticketTypeId);
}
