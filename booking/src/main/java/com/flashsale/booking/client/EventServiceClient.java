package com.flashsale.booking.client;

import com.flashsale.booking.client.dto.EventResponseDto;
import com.flashsale.booking.client.dto.TicketTypeResponseDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.UUID;

@FeignClient(
        name = "event-service",
        url = "${services.event.url}"
)
public interface EventServiceClient {

    @GetMapping("/api/v1/events/{eventId}")
    EventResponseDto getEvent(@PathVariable("eventId") UUID eventId);

    @GetMapping("/api/v1/ticket-types/{ticketTypeId}")
    TicketTypeResponseDto getTicketType(@PathVariable("ticketTypeId") UUID ticketTypeId);
}