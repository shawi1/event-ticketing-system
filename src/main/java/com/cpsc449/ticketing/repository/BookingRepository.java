package com.cpsc449.ticketing.repository;

import com.cpsc449.ticketing.entity.Booking;
import com.cpsc449.ticketing.entity.PaymentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

@Repository
public interface BookingRepository extends JpaRepository<Booking, Long> {

    // Check if an attendee has already booked a specific ticket type
    boolean existsByAttendeeAttendeeIdAndTicketTypeTicketTypeId(Long attendeeId, Long ticketTypeId);

    // Fetch all bookings for an attendee with nested associations to avoid LazyInitializationException
    @Query("SELECT b FROM Booking b " +
           "JOIN FETCH b.attendee " +
           "JOIN FETCH b.ticketType tt " +
           "JOIN FETCH tt.event " +
           "WHERE b.attendee.attendeeId = :attendeeId")
    List<Booking> findByAttendeeIdWithDetails(@Param("attendeeId") Long attendeeId);

    // Custom query: sum price of all CONFIRMED bookings for a given event
    @Query("SELECT COALESCE(SUM(b.ticketType.price), 0) FROM Booking b " +
           "WHERE b.ticketType.event.eventId = :eventId " +
           "AND b.paymentStatus = :status")
    BigDecimal calculateRevenueByEventId(@Param("eventId") Long eventId,
                                         @Param("status") PaymentStatus status);
}
