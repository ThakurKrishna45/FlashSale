package com.flashsale.booking.client.dto;

import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
public class InventoryReservationRequestDto {

    private UUID bookingId;

    private UUID ticketTypeId;

    private Integer quantity;
}