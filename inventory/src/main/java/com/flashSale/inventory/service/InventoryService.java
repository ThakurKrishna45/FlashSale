package com.flashsale.inventory.service;


import com.flashsale.inventory.dto.InventoryResponseDto;
import com.flashsale.inventory.dto.ReservationRequestDto;
import com.flashsale.inventory.dto.ReservationResponseDto;

import java.util.UUID;

public interface InventoryService {

    InventoryResponseDto initializeInventory(UUID ticketTypeId, Integer totalQuantity);

    InventoryResponseDto getInventory(UUID ticketTypeId);

    ReservationResponseDto reserveTickets(ReservationRequestDto request);

    ReservationResponseDto confirmReservation(UUID bookingId);

    ReservationResponseDto releaseReservation(UUID bookingId);

//    ReservationResponseDto getReservation(UUID bookingId);
}

