package com.flashSale.inventory.service;


import com.flashSale.inventory.dto.InventoryResponseDto;
import com.flashSale.inventory.dto.ReservationRequestDto;
import com.flashSale.inventory.dto.ReservationResponseDto;

import java.util.UUID;

public interface InventoryService {

    InventoryResponseDto initializeInventory(UUID ticketTypeId, Integer totalQuantity);

    InventoryResponseDto getInventory(UUID ticketTypeId);

    ReservationResponseDto reserveTickets(ReservationRequestDto request);

    ReservationResponseDto confirmReservation(UUID bookingId);

    ReservationResponseDto releaseReservation(UUID bookingId);

//    ReservationResponseDto getReservation(UUID bookingId);
}

