package com.flashsale.booking.repository;

import com.flashsale.booking.entity.Booking;
import com.flashsale.booking.enums.BookingStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface BookingRepository extends JpaRepository<Booking, UUID> {

    List<Booking> findByEventId(UUID eventId);

    List<Booking> findByTicketTypeId(UUID ticketTypeId);

    List<Booking> findByStatus(BookingStatus.BookingStatus status);
}