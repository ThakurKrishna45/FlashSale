package com.flashsale.booking.client.dto;

import com.flashsale.booking.enums.ReservationStatus;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
public class ReservationResponseDto {

    private UUID bookingId;

    private UUID ticketTypeId;

    private Integer quantity;

    private ReservationStatus status;

    private Instant expiresAt;

    private Instant createdAt;
}