package com.flashsale.inventory.service;

import com.flashsale.inventory.dto.*;
import com.flashsale.inventory.entity.*;
import com.flashsale.inventory.mapper.*;
import com.flashsale.inventory.repository.*;

import com.flashsale.inventory.service.impl.InventoryServiceImpl;
import jakarta.persistence.EntityNotFoundException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class InventoryServiceImplTest {

    @Mock
    private InventoryRepository inventoryRepository;

    @Mock
    private ReservationRepository reservationRepository;

    @Mock
    private InventoryMapper inventoryMapper;

    @Mock
    private ReservationMapper reservationMapper;

    @InjectMocks
    private InventoryServiceImpl inventoryService;

    private UUID ticketTypeId;
    private UUID bookingId;

    private Inventory inventory;
    private Reservation reservation;

    private InventoryResponseDto inventoryResponse;
    private ReservationResponseDto reservationResponse;

    @BeforeEach
    void setUp() {

        ticketTypeId = UUID.randomUUID();
        bookingId = UUID.randomUUID();

        inventory = new Inventory();
        inventory.setTicketTypeId(ticketTypeId);
        inventory.setTotalQuantity(100);
        inventory.setAvailableQuantity(100);
        inventory.setReservedQuantity(0);
        inventory.setSoldQuantity(0);

        reservation = new Reservation();
        reservation.setBookingId(bookingId);
        reservation.setTicketTypeId(ticketTypeId);
        reservation.setQuantity(2);
        reservation.setStatus(ReservationStatus.RESERVED);
        reservation.setExpiresAt(Instant.now().plusSeconds(600));

        inventoryResponse = InventoryResponseDto.builder()
                .ticketTypeId(ticketTypeId)
                .totalQuantity(100)
                .availableQuantity(100)
                .reservedQuantity(0)
                .soldQuantity(0)
                .build();

        reservationResponse = ReservationResponseDto.builder()
                .bookingId(bookingId)
                .ticketTypeId(ticketTypeId)
                .quantity(2)
                .status(ReservationStatus.RESERVED)
                .expiresAt(reservation.getExpiresAt())
                .build();
    }

    // ==========================================
    // 1. INITIALIZE INVENTORY TESTS
    // ==========================================

    @Test
    void initializeInventory_ShouldInitializeSuccessfully() {

        when(inventoryRepository.existsById(ticketTypeId))
                .thenReturn(false);

        when(inventoryRepository.save(any(Inventory.class)))
                .thenReturn(inventory);

        when(inventoryMapper.toResponseDto(inventory))
                .thenReturn(inventoryResponse);

        InventoryResponseDto result =
                inventoryService.initializeInventory(ticketTypeId, 100);

        assertNotNull(result);
        assertEquals(100, result.getTotalQuantity());
        assertEquals(100, result.getAvailableQuantity());

        verify(inventoryRepository).existsById(ticketTypeId);
        verify(inventoryRepository).save(any(Inventory.class));
        verify(inventoryMapper).toResponseDto(inventory);
    }

    @Test
    void initializeInventory_ShouldThrowExceptionWhenQuantityIsZero() {

        assertThrows(IllegalArgumentException.class,
                () -> inventoryService.initializeInventory(ticketTypeId, 0));

        verify(inventoryRepository, never()).save(any());
    }

    @Test
    void initializeInventory_ShouldThrowExceptionWhenQuantityIsNegative() {

        assertThrows(IllegalArgumentException.class,
                () -> inventoryService.initializeInventory(ticketTypeId, -10));

        verify(inventoryRepository, never()).save(any());
    }

    @Test
    void initializeInventory_ShouldThrowExceptionWhenInventoryAlreadyExists() {

        when(inventoryRepository.existsById(ticketTypeId))
                .thenReturn(true);

        assertThrows(IllegalStateException.class,
                () -> inventoryService.initializeInventory(ticketTypeId, 100));

        verify(inventoryRepository, never()).save(any());
    }

    // ==========================================
    // 2. GET INVENTORY TESTS
    // ==========================================

    @Test
    void getInventory_ShouldReturnInventorySuccessfully() {

        when(inventoryRepository.findById(ticketTypeId))
                .thenReturn(Optional.of(inventory));

        when(inventoryMapper.toResponseDto(inventory))
                .thenReturn(inventoryResponse);

        InventoryResponseDto result =
                inventoryService.getInventory(ticketTypeId);

        assertNotNull(result);
        assertEquals(ticketTypeId, result.getTicketTypeId());
        assertEquals(100, result.getTotalQuantity());

        verify(inventoryRepository).findById(ticketTypeId);
        verify(inventoryMapper).toResponseDto(inventory);
    }

    @Test
    void getInventory_ShouldThrowExceptionWhenInventoryNotFound() {

        when(inventoryRepository.findById(ticketTypeId))
                .thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class,
                () -> inventoryService.getInventory(ticketTypeId));

        verify(inventoryMapper, never()).toResponseDto(any());
    }

    // ==========================================
    // 3. RESERVE TICKETS TESTS
    // ==========================================

    private ReservationRequestDto createReservationRequest(
            UUID bookingId, UUID ticketTypeId, Integer quantity) {

        ReservationRequestDto request = new ReservationRequestDto();

        request.setBookingId(bookingId);
        request.setTicketTypeId(ticketTypeId);
        request.setQuantity(quantity);

        return request;
    }

    @Test
    void reserveTickets_ShouldReserveSuccessfully() {

        ReservationRequestDto request =
                createReservationRequest(bookingId, ticketTypeId, 2);

        when(reservationRepository.findByBookingId(bookingId))
                .thenReturn(Optional.empty());

        when(inventoryRepository.reserveTickets(ticketTypeId, 2))
                .thenReturn(1);

        when(reservationRepository.save(any(Reservation.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        when(reservationMapper.toResponseDto(any(Reservation.class)))
                .thenReturn(reservationResponse);

        ReservationResponseDto result =
                inventoryService.reserveTickets(request);

        assertNotNull(result);
        assertEquals(bookingId, result.getBookingId());
        assertEquals(ReservationStatus.RESERVED, result.getStatus());

        verify(inventoryRepository).reserveTickets(ticketTypeId, 2);
        verify(reservationRepository).save(any(Reservation.class));
    }

    @Test
    void reserveTickets_ShouldThrowExceptionWhenQuantityIsZero() {

        ReservationRequestDto request =
                createReservationRequest(bookingId, ticketTypeId, 0);

        assertThrows(IllegalArgumentException.class,
                () -> inventoryService.reserveTickets(request));

        verify(reservationRepository, never()).findByBookingId(any());
        verify(inventoryRepository, never()).reserveTickets(any(), anyInt());
    }

    @Test
    void reserveTickets_ShouldReturnExistingReservationForSameRequest() {

        ReservationRequestDto request =
                createReservationRequest(bookingId, ticketTypeId, 2);

        when(reservationRepository.findByBookingId(bookingId))
                .thenReturn(Optional.of(reservation));

        when(reservationMapper.toResponseDto(reservation))
                .thenReturn(reservationResponse);

        ReservationResponseDto result =
                inventoryService.reserveTickets(request);

        assertNotNull(result);
        assertEquals(bookingId, result.getBookingId());

        verify(inventoryRepository, never()).reserveTickets(any(), anyInt());
        verify(reservationRepository, never()).save(any());
    }

    @Test
    void reserveTickets_ShouldThrowExceptionWhenBookingIdHasDifferentDetails() {

        ReservationRequestDto request =
                createReservationRequest(bookingId, ticketTypeId, 5);

        when(reservationRepository.findByBookingId(bookingId))
                .thenReturn(Optional.of(reservation));

        assertThrows(IllegalStateException.class,
                () -> inventoryService.reserveTickets(request));

        verify(inventoryRepository, never()).reserveTickets(any(), anyInt());
        verify(reservationRepository, never()).save(any());
    }

    @Test
    void reserveTickets_ShouldThrowExceptionWhenInventoryDoesNotExist() {

        ReservationRequestDto request =
                createReservationRequest(bookingId, ticketTypeId, 2);

        when(reservationRepository.findByBookingId(bookingId))
                .thenReturn(Optional.empty());

        when(inventoryRepository.reserveTickets(ticketTypeId, 2))
                .thenReturn(0);

        when(inventoryRepository.existsById(ticketTypeId))
                .thenReturn(false);

        assertThrows(EntityNotFoundException.class,
                () -> inventoryService.reserveTickets(request));

        verify(reservationRepository, never()).save(any());
    }

    @Test
    void reserveTickets_ShouldThrowExceptionWhenInventoryIsInsufficient() {

        ReservationRequestDto request =
                createReservationRequest(bookingId, ticketTypeId, 2);

        when(reservationRepository.findByBookingId(bookingId))
                .thenReturn(Optional.empty());

        when(inventoryRepository.reserveTickets(ticketTypeId, 2))
                .thenReturn(0);

        when(inventoryRepository.existsById(ticketTypeId))
                .thenReturn(true);

        assertThrows(IllegalStateException.class,
                () -> inventoryService.reserveTickets(request));

        verify(reservationRepository, never()).save(any());
    }

    // ==========================================
    // 4. CONFIRM RESERVATION TESTS
    // ==========================================

    @Test
    void confirmReservation_ShouldConfirmSuccessfully() {

        when(reservationRepository.findByBookingIdForUpdate(bookingId))
                .thenReturn(Optional.of(reservation));

        when(inventoryRepository.confirmTickets(ticketTypeId, 2))
                .thenReturn(1);

        reservation.setExpiresAt(Instant.now().plusSeconds(600));

        when(reservationRepository.save(any(Reservation.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        when(reservationMapper.toResponseDto(any(Reservation.class)))
                .thenReturn(reservationResponse);

        ReservationResponseDto result =
                inventoryService.confirmReservation(bookingId);

        assertNotNull(result);
        assertEquals(ReservationStatus.CONFIRMED, reservation.getStatus());

        verify(inventoryRepository).confirmTickets(ticketTypeId, 2);
        verify(reservationRepository).save(reservation);
    }

    @Test
    void confirmReservation_ShouldReturnExistingWhenAlreadyConfirmed() {

        reservation.setStatus(ReservationStatus.CONFIRMED);

        when(reservationRepository.findByBookingIdForUpdate(bookingId))
                .thenReturn(Optional.of(reservation));

        when(reservationMapper.toResponseDto(reservation))
                .thenReturn(reservationResponse);

        ReservationResponseDto result =
                inventoryService.confirmReservation(bookingId);

        assertNotNull(result);

        verify(inventoryRepository, never()).confirmTickets(any(), anyInt());
        verify(reservationRepository, never()).save(any());
    }

    @Test
    void confirmReservation_ShouldThrowExceptionWhenReservationNotFound() {

        when(reservationRepository.findByBookingIdForUpdate(bookingId))
                .thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class,
                () -> inventoryService.confirmReservation(bookingId));

        verify(inventoryRepository, never()).confirmTickets(any(), anyInt());
    }

    @Test
    void confirmReservation_ShouldThrowExceptionWhenReservationIsReleased() {

        reservation.setStatus(ReservationStatus.RELEASED);

        when(reservationRepository.findByBookingIdForUpdate(bookingId))
                .thenReturn(Optional.of(reservation));

        assertThrows(IllegalStateException.class,
                () -> inventoryService.confirmReservation(bookingId));

        verify(inventoryRepository, never()).confirmTickets(any(), anyInt());
    }

    @Test
    void confirmReservation_ShouldThrowExceptionWhenReservationIsExpired() {

        reservation.setExpiresAt(Instant.now().minusSeconds(60));

        when(reservationRepository.findByBookingIdForUpdate(bookingId))
                .thenReturn(Optional.of(reservation));

        assertThrows(IllegalStateException.class,
                () -> inventoryService.confirmReservation(bookingId));

        verify(inventoryRepository, never()).confirmTickets(any(), anyInt());
        verify(reservationRepository, never()).save(any());
    }

    @Test
    void confirmReservation_ShouldThrowExceptionWhenInventoryUpdateFails() {

        reservation.setExpiresAt(Instant.now().plusSeconds(600));

        when(reservationRepository.findByBookingIdForUpdate(bookingId))
                .thenReturn(Optional.of(reservation));

        when(inventoryRepository.confirmTickets(ticketTypeId, 2))
                .thenReturn(0);

        assertThrows(IllegalStateException.class,
                () -> inventoryService.confirmReservation(bookingId));

        verify(reservationRepository, never()).save(any());
    }

    // ==========================================
    // 5. RELEASE RESERVATION TESTS
    // ==========================================

    @Test
    void releaseReservation_ShouldReleaseSuccessfully() {

        when(reservationRepository.findByBookingIdForUpdate(bookingId))
                .thenReturn(Optional.of(reservation));

        when(inventoryRepository.releaseTickets(ticketTypeId, 2))
                .thenReturn(1);

        when(reservationRepository.save(any(Reservation.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        when(reservationMapper.toResponseDto(any(Reservation.class)))
                .thenReturn(reservationResponse);

        ReservationResponseDto result =
                inventoryService.releaseReservation(bookingId);

        assertNotNull(result);
        assertEquals(ReservationStatus.RELEASED, reservation.getStatus());

        verify(inventoryRepository).releaseTickets(ticketTypeId, 2);
        verify(reservationRepository).save(reservation);
    }

    @Test
    void releaseReservation_ShouldReturnExistingWhenAlreadyReleased() {

        reservation.setStatus(ReservationStatus.RELEASED);

        when(reservationRepository.findByBookingIdForUpdate(bookingId))
                .thenReturn(Optional.of(reservation));

        when(reservationMapper.toResponseDto(reservation))
                .thenReturn(reservationResponse);

        ReservationResponseDto result =
                inventoryService.releaseReservation(bookingId);

        assertNotNull(result);

        verify(inventoryRepository, never()).releaseTickets(any(), anyInt());
        verify(reservationRepository, never()).save(any());
    }

    @Test
    void releaseReservation_ShouldThrowExceptionWhenReservationNotFound() {

        when(reservationRepository.findByBookingIdForUpdate(bookingId))
                .thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class,
                () -> inventoryService.releaseReservation(bookingId));

        verify(inventoryRepository, never()).releaseTickets(any(), anyInt());
    }

    @Test
    void releaseReservation_ShouldThrowExceptionWhenReservationIsConfirmed() {

        reservation.setStatus(ReservationStatus.CONFIRMED);

        when(reservationRepository.findByBookingIdForUpdate(bookingId))
                .thenReturn(Optional.of(reservation));

        assertThrows(IllegalStateException.class,
                () -> inventoryService.releaseReservation(bookingId));

        verify(inventoryRepository, never()).releaseTickets(any(), anyInt());
    }

    @Test
    void releaseReservation_ShouldThrowExceptionWhenInventoryUpdateFails() {

        when(reservationRepository.findByBookingIdForUpdate(bookingId))
                .thenReturn(Optional.of(reservation));

        when(inventoryRepository.releaseTickets(ticketTypeId, 2))
                .thenReturn(0);

        assertThrows(IllegalStateException.class,
                () -> inventoryService.releaseReservation(bookingId));

        verify(reservationRepository, never()).save(any());
    }
}
