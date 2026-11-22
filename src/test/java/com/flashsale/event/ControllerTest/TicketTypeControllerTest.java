
package com.flashsale.event.ControllerTest;

import tools.jackson.databind.ObjectMapper;
import com.flashsale.event.controller.TicketTypeController;
import com.flashsale.event.entity.dto.TicketTypeRequestDto;
import com.flashsale.event.entity.dto.TicketTypeResponseDto;
import com.flashsale.event.service.TicketTypeService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(TicketTypeController.class)
class TicketTypeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private TicketTypeService ticketTypeService;

    private UUID eventId;
    private UUID ticketTypeId;

    private TicketTypeRequestDto requestDto;
    private TicketTypeResponseDto responseDto;

    @BeforeEach
    void setUp() {
        eventId = UUID.randomUUID();
        ticketTypeId = UUID.randomUUID();

        requestDto = new TicketTypeRequestDto();
        requestDto.setName("VIP");
        requestDto.setPrice(new BigDecimal("100.00"));
        requestDto.setCurrency("USD");
        requestDto.setTotalQuantity(500);

        responseDto = TicketTypeResponseDto.builder()
                .id(ticketTypeId)
                .eventId(eventId)
                .name("VIP")
                .price(new BigDecimal("100.00"))
                .currency("USD")
                .totalQuantity(500)
                .build();
    }

    // POST: Add Ticket Type
    @Test
    void addTicketType_shouldReturnCreated() throws Exception {

        when(ticketTypeService.addTicketType(
                eq(eventId),
                any(TicketTypeRequestDto.class)
        )).thenReturn(responseDto);

        mockMvc.perform(post("/api/v1/ticket-types/{eventId}", eventId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(ticketTypeId.toString()))
                .andExpect(jsonPath("$.eventId").value(eventId.toString()))
                .andExpect(jsonPath("$.name").value("VIP"))
                .andExpect(jsonPath("$.price").value(100.00))
                .andExpect(jsonPath("$.currency").value("USD"))
                .andExpect(jsonPath("$.totalQuantity").value(500));

        verify(ticketTypeService).addTicketType(any(UUID.class), any(TicketTypeRequestDto.class));
    }

    @Test
    void addTicketType_shouldReturnBadRequest_whenInvalidRequest() throws Exception {

        requestDto.setName("");

        mockMvc.perform(post("/api/v1/ticket-types/{eventId}", eventId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDto)))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(ticketTypeService);
    }

    // GET: Get All Ticket Types Of Event
    @Test
    void getAllTicketsOfEvent_shouldReturnTicketList() throws Exception {

        when(ticketTypeService.getTicketTypesByEvent(eventId))
                .thenReturn(List.of(responseDto));

        mockMvc.perform(get("/api/v1/ticket-types/event/{eventId}", eventId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(ticketTypeId.toString()))
                .andExpect(jsonPath("$[0].name").value("VIP"));

        verify(ticketTypeService).getTicketTypesByEvent(eventId);
    }

    @Test
    void getAllTicketsOfEvent_shouldReturnEmptyList() throws Exception {

        when(ticketTypeService.getTicketTypesByEvent(eventId))
                .thenReturn(List.of());

        mockMvc.perform(get("/api/v1/ticket-types/event/{eventId}", eventId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));

        verify(ticketTypeService).getTicketTypesByEvent(eventId);
    }

    // GET: Get Ticket Type By ID
    @Test
    void getTicketType_shouldReturnTicketType() throws Exception {

        when(ticketTypeService.getTicketType(ticketTypeId))
                .thenReturn(responseDto);

        mockMvc.perform(get("/api/v1/ticket-types/{ticketTypeId}", ticketTypeId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(ticketTypeId.toString()))
                .andExpect(jsonPath("$.eventId").value(eventId.toString()))
                .andExpect(jsonPath("$.name").value("VIP"))
                .andExpect(jsonPath("$.price").value(100.00));

        verify(ticketTypeService).getTicketType(ticketTypeId);
    }

    // PUT: Update Ticket Type
    @Test
    void updateTicketType_shouldReturnNoContent() throws Exception {

        doNothing().when(ticketTypeService)
                .updateTicketType(ticketTypeId, requestDto);

        mockMvc.perform(put("/api/v1/ticket-types/{ticketTypeId}", ticketTypeId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDto)))
                .andExpect(status().isNoContent());

        verify(ticketTypeService).updateTicketType(
                any(UUID.class),
                any(TicketTypeRequestDto.class)
        );
    }

    @Test
    void updateTicketType_shouldReturnBadRequest_whenInvalidRequest() throws Exception {

        requestDto.setPrice(BigDecimal.ZERO);

        mockMvc.perform(put("/api/v1/ticket-types/{ticketTypeId}", ticketTypeId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDto)))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(ticketTypeService);
    }
}
