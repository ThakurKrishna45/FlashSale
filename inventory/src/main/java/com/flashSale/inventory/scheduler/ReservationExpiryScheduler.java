package com.flashSale.inventory.scheduler;

import com.flashSale.inventory.entity.Reservation;
import com.flashSale.inventory.entity.ReservationStatus;
import com.flashSale.inventory.repository.ReservationRepository;
import com.flashSale.inventory.service.InventoryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class ReservationExpiryScheduler {

    private final ReservationRepository reservationRepository;
    private final InventoryService inventoryService;

    @Scheduled(fixedDelay = 30000)
    public void releaseExpiredReservations() {

        List<Reservation> expiredReservations =
                reservationRepository.findByStatusAndExpiresAtBefore(
                        ReservationStatus.RESERVED,
                        Instant.now()
                );

        for (Reservation reservation : expiredReservations) {

            try {
                inventoryService.releaseReservation(
                        reservation.getBookingId()
                );

                log.info(
                        "Expired reservation released. Booking ID: {}",
                        reservation.getBookingId()
                );

            } catch (Exception ex) {
                log.error(
                        "Failed to release expired reservation. Booking ID: {}",
                        reservation.getBookingId(),
                        ex
                );
            }
        }
    }
}