package com.flashsale.inventory.controller;

import tools.jackson.databind.ObjectMapper;

import com.flashsale.inventory.dto.InventoryInitializationRequestDto;
import com.flashsale.inventory.dto.InventoryResponseDto;
import com.flashsale.inventory.dto.ReservationRequestDto;
import com.flashsale.inventory.dto.ReservationResponseDto;

import com.flashsale.inventory.service.InventoryService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;

import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.mockito.Mockito.*;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(InventoryController.class)
class InventoryControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private InventoryService inventoryService;

    private UUID ticketTypeId;
    private UUID bookingId;

    @BeforeEach
    void setUp() {
        ticketTypeId = UUID.randomUUID();
        bookingId = UUID.randomUUID();
    }

    // 1. Initialize Inventory

    @Test
    void initializeInventory_ShouldReturnCreated() throws Exception {

        InventoryInitializationRequestDto request = new InventoryInitializationRequestDto();
        request.setTotalQuantity(100);

        InventoryResponseDto response =
                InventoryResponseDto.builder()
                        .build();

        when(inventoryService.initializeInventory(ticketTypeId, 100))
                .thenReturn(response);

        mockMvc.perform(post("/api/v1/inventory/{ticketTypeId}", ticketTypeId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated());

        verify(inventoryService, times(1))
                .initializeInventory(ticketTypeId, 100);
    }

    // 2. Get Inventory

    @Test
    void getInventory_ShouldReturnOk() throws Exception {

        InventoryResponseDto response =
                InventoryResponseDto.builder()
                        .build();

        when(inventoryService.getInventory(ticketTypeId))
                .thenReturn(response);

        mockMvc.perform(get("/api/v1/inventory/{ticketTypeId}", ticketTypeId))
                .andExpect(status().isOk());

        verify(inventoryService, times(1))
                .getInventory(ticketTypeId);
    }

    // 3. Reserve Tickets

    @Test
    void reserveTickets_ShouldReturnCreated() throws Exception {

        ReservationRequestDto request =new ReservationRequestDto();
        request.setQuantity(100);
        request.setBookingId(UUID.randomUUID());
        request.setTicketTypeId(UUID.randomUUID());
        ReservationResponseDto response =
                ReservationResponseDto.builder()
                        .build();

        when(inventoryService.reserveTickets(any(ReservationRequestDto.class)))
                .thenReturn(response);

        mockMvc.perform(post("/api/v1/reservations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated());

        verify(inventoryService, times(1))
                .reserveTickets(any(ReservationRequestDto.class));
    }

    // 4. Confirm Reservation

    @Test
    void confirmReservation_ShouldReturnOk() throws Exception {

        ReservationResponseDto response =
                ReservationResponseDto.builder()
                        .build();

        when(inventoryService.confirmReservation(bookingId))
                .thenReturn(response);

        mockMvc.perform(post("/api/v1/reservations/{bookingId}/confirm", bookingId))
                .andExpect(status().isOk());

        verify(inventoryService, times(1))
                .confirmReservation(bookingId);
    }

    // 5. Release Reservation

    @Test
    void releaseReservation_ShouldReturnOk() throws Exception {

        ReservationResponseDto response =
                ReservationResponseDto.builder()
                        .build();

        when(inventoryService.releaseReservation(bookingId))
                .thenReturn(response);

        mockMvc.perform(post("/api/v1/reservations/{bookingId}/release", bookingId))
                .andExpect(status().isOk());

        verify(inventoryService, times(1))
                .releaseReservation(bookingId);
    }
}
