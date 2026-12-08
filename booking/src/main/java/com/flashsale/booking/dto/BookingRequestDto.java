package com.flashsale.booking.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
public class BookingRequestDto {

    @NotNull(message = "Event ID is required")
    private UUID eventId;

    @NotNull(message = "Ticket type ID is required")
    private UUID ticketTypeId;

    @NotNull(message = "Quantity is required")
    @Positive(message = "Quantity must be greater than zero")
    private Integer quantity;
}