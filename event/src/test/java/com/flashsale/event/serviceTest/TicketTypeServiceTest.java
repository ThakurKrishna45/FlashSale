
package com.flashsale.event.serviceTest;

import com.flashsale.event.entity.Event;
import com.flashsale.event.entity.TicketType;
import com.flashsale.event.entity.dto.TicketTypeRequestDto;
import com.flashsale.event.entity.dto.TicketTypeResponseDto;
import com.flashsale.event.exception.ResourceNotFoundException;
import com.flashsale.event.mapper.TicketTypeMapper;
import com.flashsale.event.repository.EventRepository;
import com.flashsale.event.repository.TicketTypeRepository;
import com.flashsale.event.service.Impementation.TicketTyperServiceImpl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TicketTypeServiceTest {

    @Mock
    private TicketTypeRepository ticketTypeRepository;

    @Mock
    private EventRepository eventRepository;

    @Mock
    private TicketTypeMapper mapper;

    @InjectMocks
    private TicketTyperServiceImpl ticketTypeService;

    private UUID eventId;
    private UUID ticketTypeId;

    private Event event;
    private TicketType ticketType;

    private TicketTypeRequestDto requestDto;
    private TicketTypeResponseDto responseDto;

    @BeforeEach
    void setUp() {

        eventId = UUID.randomUUID();
        ticketTypeId = UUID.randomUUID();

        event = mock(Event.class);
        ticketType = mock(TicketType.class);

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

    // 1. Add Ticket Type - Success
    @Test
    void addTicketType_shouldReturnTicketType() {

        when(eventRepository.findById(eventId))
                .thenReturn(Optional.of(event));

        when(mapper.toTicketType(requestDto))
                .thenReturn(ticketType);

        when(ticketTypeRepository.save(ticketType))
                .thenReturn(ticketType);

        when(mapper.toResponseDto(ticketType))
                .thenReturn(responseDto);

        TicketTypeResponseDto result =
                ticketTypeService.addTicketType(eventId, requestDto);

        assertNotNull(result);
        assertEquals(ticketTypeId, result.getId());
        assertEquals("VIP", result.getName());
        assertEquals(new BigDecimal("100.00"), result.getPrice());

        verify(eventRepository).findById(eventId);
        verify(mapper).toTicketType(requestDto);
        verify(event).addTicketType(ticketType);
        verify(ticketTypeRepository).save(ticketType);
        verify(mapper).toResponseDto(ticketType);
    }

    // 2. Add Ticket Type - Event Not Found
    @Test
    void addTicketType_shouldThrowException_whenEventNotFound() {

        when(eventRepository.findById(eventId))
                .thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> ticketTypeService.addTicketType(eventId, requestDto));

        verify(eventRepository).findById(eventId);
        verifyNoInteractions(mapper, ticketTypeRepository);
    }

    // 3. Update Ticket Type - Success
    @Test
    void updateTicketType_shouldUpdateTicketType() {

        when(ticketTypeRepository.findById(ticketTypeId))
                .thenReturn(Optional.of(ticketType));

        ticketTypeService.updateTicketType(ticketTypeId, requestDto);

        verify(ticketTypeRepository).findById(ticketTypeId);
        verify(mapper).updateTicketType(requestDto, ticketType);
    }

    // 4. Update Ticket Type - Not Found
    @Test
    void updateTicketType_shouldThrowException_whenTicketNotFound() {

        when(ticketTypeRepository.findById(ticketTypeId))
                .thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> ticketTypeService.updateTicketType(ticketTypeId, requestDto));

        verify(ticketTypeRepository).findById(ticketTypeId);
        verifyNoInteractions(mapper);
    }

    // 5. Get Ticket Type - Success
    @Test
    void getTicketType_shouldReturnTicketType() {

        when(ticketTypeRepository.findById(ticketTypeId))
                .thenReturn(Optional.of(ticketType));

        when(mapper.toResponseDto(ticketType))
                .thenReturn(responseDto);

        TicketTypeResponseDto result =
                ticketTypeService.getTicketType(ticketTypeId);

        assertNotNull(result);
        assertEquals(ticketTypeId, result.getId());
        assertEquals("VIP", result.getName());

        verify(ticketTypeRepository).findById(ticketTypeId);
        verify(mapper).toResponseDto(ticketType);
    }

    // 6. Get Ticket Type - Not Found
    @Test
    void getTicketType_shouldThrowException_whenNotFound() {

        when(ticketTypeRepository.findById(ticketTypeId))
                .thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> ticketTypeService.getTicketType(ticketTypeId));

        verify(ticketTypeRepository).findById(ticketTypeId);
        verifyNoInteractions(mapper);
    }

    // 7. Get All Ticket Types By Event - Success
    @Test
    void getTicketTypesByEvent_shouldReturnTicketTypes() {

        TicketType secondTicket = mock(TicketType.class);

        when(eventRepository.findById(eventId))
                .thenReturn(Optional.of(event));

        when(event.getTicketTypes())
                .thenReturn(List.of(ticketType, secondTicket));

        TicketTypeResponseDto secondResponse = TicketTypeResponseDto.builder()
                .id(UUID.randomUUID())
                .eventId(eventId)
                .name("Regular")
                .price(new BigDecimal("50.00"))
                .currency("USD")
                .totalQuantity(1000)
                .build();

        when(mapper.toResponseDto(ticketType))
                .thenReturn(responseDto);

        when(mapper.toResponseDto(secondTicket))
                .thenReturn(secondResponse);

        List<TicketTypeResponseDto> result =
                ticketTypeService.getTicketTypesByEvent(eventId);

        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("VIP", result.get(0).getName());
        assertEquals("Regular", result.get(1).getName());

        verify(eventRepository).findById(eventId);
        verify(event).getTicketTypes();
        verify(mapper, times(2)).toResponseDto(any(TicketType.class));
    }

    // 8. Get All Ticket Types By Event - Empty List
    @Test
    void getTicketTypesByEvent_shouldReturnEmptyList() {

        when(eventRepository.findById(eventId))
                .thenReturn(Optional.of(event));

        when(event.getTicketTypes())
                .thenReturn(List.of());

        List<TicketTypeResponseDto> result =
                ticketTypeService.getTicketTypesByEvent(eventId);

        assertNotNull(result);
        assertTrue(result.isEmpty());

        verify(eventRepository).findById(eventId);
        verify(event).getTicketTypes();
        verifyNoInteractions(mapper);
    }

    // 9. Get All Ticket Types By Event - Event Not Found
    @Test
    void getTicketTypesByEvent_shouldThrowException_whenEventNotFound() {

        when(eventRepository.findById(eventId))
                .thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> ticketTypeService.getTicketTypesByEvent(eventId));

        verify(eventRepository).findById(eventId);
        verifyNoInteractions(mapper);
    }
}
