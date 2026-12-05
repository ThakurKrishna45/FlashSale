package com.flashSale.inventory.dto;

import com.flashSale.inventory.entity.ReservationStatus;
import lombok.Builder;
import lombok.Getter;

import java.time.Instant;
import java.util.UUID;

@Getter
@Builder
public class ReservationResponseDto {

    private UUID id;
    private UUID bookingId;
    private UUID ticketTypeId;
    private Integer quantity;
    private ReservationStatus status;
    private Instant expiresAt;
    private Instant createdAt;
}
