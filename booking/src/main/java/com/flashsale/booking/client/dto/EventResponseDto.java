package com.flashsale.booking.client.dto;

import lombok.Getter;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
public class EventResponseDto {

    private UUID id;
    private String name;
    private String venue;
    private Instant startsAt;
    //    private EventStatus status;
    private String status;
    private Instant createdAt;
}