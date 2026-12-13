package com.flashsale.inventory.controller;

import com.flashsale.inventory.dto.InventoryInitializationRequestDto;
import com.flashsale.inventory.dto.InventoryResponseDto;
import com.flashsale.inventory.dto.ReservationRequestDto;
import com.flashsale.inventory.dto.ReservationResponseDto;
import com.flashsale.inventory.service.InventoryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class InventoryController {

    private final InventoryService inventoryService;

    // Initialize inventory for a ticket type
    @PostMapping("/inventory/{ticketTypeId}")
    public ResponseEntity<InventoryResponseDto> initializeInventory(@PathVariable UUID ticketTypeId,
            @Valid @RequestBody InventoryInitializationRequestDto request) {

        InventoryResponseDto response = inventoryService.initializeInventory(ticketTypeId,request.getTotalQuantity());

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // Get inventory / availability
    @GetMapping("/inventory/{ticketTypeId}")
    public ResponseEntity<InventoryResponseDto> getInventory(@PathVariable UUID ticketTypeId) {

        return ResponseEntity.ok(inventoryService.getInventory(ticketTypeId));
    }

    // Reserve tickets
    @PostMapping("/reservations")
    public ResponseEntity<ReservationResponseDto> reserveTickets(@Valid @RequestBody ReservationRequestDto request) {

        ReservationResponseDto response =
                inventoryService.reserveTickets(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // Confirm reservation
    @PostMapping("/reservations/{bookingId}/confirm")
    public ResponseEntity<ReservationResponseDto> confirmReservation(
            @PathVariable UUID bookingId) {

        return ResponseEntity.ok(
                inventoryService.confirmReservation(bookingId)
        );
    }

    // Release reservation
    @PostMapping("/reservations/{bookingId}/release")
    public ResponseEntity<ReservationResponseDto> releaseReservation(
            @PathVariable UUID bookingId) {

        return ResponseEntity.ok(
                inventoryService.releaseReservation(bookingId)
        );
    }

    @GetMapping("/reservations/{bookingId}")
    public ResponseEntity<ReservationResponseDto> getReservation(
            @PathVariable UUID bookingId) {
        return ResponseEntity.ok(inventoryService.getReservation(bookingId));
    }
}
