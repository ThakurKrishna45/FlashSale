package com.flashsale.booking.dto;

import com.flashsale.booking.enums.BookingStatus;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Getter
@Builder
public class BookingResponseDto {

    private UUID id;

    private UUID eventId;

    private UUID ticketTypeId;

    private Integer quantity;

    private BigDecimal unitPrice;

    private BigDecimal totalAmount;

    private String currency;

    private BookingStatus.BookingStatus status;

    private String failureReason;

    private Instant createdAt;

    private Instant updatedAt;
}