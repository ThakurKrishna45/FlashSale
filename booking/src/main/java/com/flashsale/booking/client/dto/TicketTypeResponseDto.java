package com.flashsale.booking.client.dto;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.UUID;

@Getter
@Setter
public class TicketTypeResponseDto {

    private UUID id;
    private UUID eventId;
    private String name;
    private BigDecimal price;
    private String currency;
    private Integer totalQuantity;
}