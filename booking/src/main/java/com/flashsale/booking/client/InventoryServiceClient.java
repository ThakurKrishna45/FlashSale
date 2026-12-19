package com.flashsale.booking.client;

import com.flashsale.booking.client.dto.InventoryReservationRequestDto;
import com.flashsale.booking.client.dto.ReservationResponseDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.UUID;

@FeignClient(
        name = "inventory-service",
        url = "${services.inventory.url}"
)
public interface InventoryServiceClient {

    @PostMapping("/api/v1/reservations")
    ReservationResponseDto reserveTickets(@RequestBody InventoryReservationRequestDto request);

    @PostMapping("/api/v1/reservations/{bookingId}/confirm")
    ReservationResponseDto confirmReservation(@PathVariable("bookingId") UUID bookingId);

    @PostMapping("/api/v1/reservations/{bookingId}/release")
    ReservationResponseDto releaseReservation(@PathVariable("bookingId") UUID bookingId);

    @GetMapping("/api/v1/reservations/{bookingId}")
    ReservationResponseDto getReservation(
            @PathVariable("bookingId") UUID bookingId
    );
}