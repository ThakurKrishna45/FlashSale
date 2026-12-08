
package com.flashSale.inventory.scheduler;

import com.flashSale.inventory.entity.Reservation;
import com.flashSale.inventory.entity.ReservationStatus;
import com.flashSale.inventory.repository.ReservationRepository;
import com.flashSale.inventory.service.InventoryService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReservationExpirySchedulerTest {

    @Mock
    private ReservationRepository reservationRepository;

    @Mock
    private InventoryService inventoryService;

    @InjectMocks
    private ReservationExpiryScheduler reservationExpiryScheduler;

    private Reservation reservation1;
    private Reservation reservation2;

    private UUID bookingId1;
    private UUID bookingId2;

    @BeforeEach
    void setUp() {

        bookingId1 = UUID.randomUUID();
        bookingId2 = UUID.randomUUID();

        reservation1 = new Reservation();
        reservation1.setBookingId(bookingId1);
        reservation1.setStatus(ReservationStatus.RESERVED);
        reservation1.setExpiresAt(Instant.now().minusSeconds(60));

        reservation2 = new Reservation();
        reservation2.setBookingId(bookingId2);
        reservation2.setStatus(ReservationStatus.RESERVED);
        reservation2.setExpiresAt(Instant.now().minusSeconds(120));
    }

    // 1. Release a single expired reservation

    @Test
    void releaseExpiredReservations_ShouldReleaseSingleExpiredReservation() {

        when(reservationRepository.findByStatusAndExpiresAtBefore(
                eq(ReservationStatus.RESERVED),
                any(Instant.class)
        )).thenReturn(List.of(reservation1));

        reservationExpiryScheduler.releaseExpiredReservations();

        verify(inventoryService, times(1))
                .releaseReservation(bookingId1);
    }

    // 2. Release multiple expired reservations

    @Test
    void releaseExpiredReservations_ShouldReleaseAllExpiredReservations() {

        when(reservationRepository.findByStatusAndExpiresAtBefore(
                eq(ReservationStatus.RESERVED),
                any(Instant.class)
        )).thenReturn(List.of(reservation1, reservation2));

        reservationExpiryScheduler.releaseExpiredReservations();

        verify(inventoryService, times(1))
                .releaseReservation(bookingId1);

        verify(inventoryService, times(1))
                .releaseReservation(bookingId2);
    }

    // 3. No expired reservations

    @Test
    void releaseExpiredReservations_ShouldDoNothingWhenNoExpiredReservations() {

        when(reservationRepository.findByStatusAndExpiresAtBefore(
                eq(ReservationStatus.RESERVED),
                any(Instant.class)
        )).thenReturn(List.of());

        reservationExpiryScheduler.releaseExpiredReservations();

        verify(inventoryService, never())
                .releaseReservation(any(UUID.class));
    }

    // 4. Continue processing when one reservation fails

    @Test
    void releaseExpiredReservations_ShouldContinueWhenOneReservationFails() {

        when(reservationRepository.findByStatusAndExpiresAtBefore(
                eq(ReservationStatus.RESERVED),
                any(Instant.class)
        )).thenReturn(List.of(reservation1, reservation2));

        doThrow(new RuntimeException("Release failed"))
                .when(inventoryService)
                .releaseReservation(bookingId1);

        reservationExpiryScheduler.releaseExpiredReservations();

        verify(inventoryService, times(1))
                .releaseReservation(bookingId1);

        verify(inventoryService, times(1))
                .releaseReservation(bookingId2);
    }

    // 5. Verify repository is called with RESERVED status

    @Test
    void releaseExpiredReservations_ShouldFetchOnlyReservedReservations() {

        when(reservationRepository.findByStatusAndExpiresAtBefore(
                eq(ReservationStatus.RESERVED),
                any(Instant.class)
        )).thenReturn(List.of());

        reservationExpiryScheduler.releaseExpiredReservations();

        verify(reservationRepository, times(1))
                .findByStatusAndExpiresAtBefore(
                        eq(ReservationStatus.RESERVED),
                        any(Instant.class)
                );
    }

    // 6. Verify scheduler handles all failures gracefully

    @Test
    void releaseExpiredReservations_ShouldNotThrowExceptionWhenAllReleasesFail() {

        when(reservationRepository.findByStatusAndExpiresAtBefore(
                eq(ReservationStatus.RESERVED),
                any(Instant.class)
        )).thenReturn(List.of(reservation1, reservation2));

        doThrow(new RuntimeException("First release failed"))
                .when(inventoryService)
                .releaseReservation(bookingId1);

        doThrow(new RuntimeException("Second release failed"))
                .when(inventoryService)
                .releaseReservation(bookingId2);

        reservationExpiryScheduler.releaseExpiredReservations();

        verify(inventoryService, times(1))
                .releaseReservation(bookingId1);

        verify(inventoryService, times(1))
                .releaseReservation(bookingId2);
    }
}
