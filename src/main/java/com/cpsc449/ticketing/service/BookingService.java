package com.cpsc449.ticketing.service;

import com.cpsc449.ticketing.dto.BookingRequestDTO;
import com.cpsc449.ticketing.dto.BookingResponseDTO;
import com.cpsc449.ticketing.dto.RevenueDTO;
import com.cpsc449.ticketing.entity.*;
import com.cpsc449.ticketing.exception.BusinessException;
import com.cpsc449.ticketing.exception.ResourceNotFoundException;
import com.cpsc449.ticketing.repository.AttendeeRepository;
import com.cpsc449.ticketing.repository.BookingRepository;
import com.cpsc449.ticketing.repository.EventRepository;
import com.cpsc449.ticketing.repository.TicketTypeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class BookingService {

    private final BookingRepository bookingRepository;
    private final AttendeeRepository attendeeRepository;
    private final TicketTypeRepository ticketTypeRepository;
    private final EventRepository eventRepository;

    /**
     * Books a ticket for an attendee. Enforces all business rules:
     * 1. Ticket type must exist and have available quantity.
     * 2. Attendee must not have already booked the same ticket type.
     * 3. Decrements quantity_available by 1.
     * 4. Generates a unique booking reference: TKT-{year}-{zero-padded id}.
     * 5. Sets booking_date to current timestamp.
     * 6. Sets payment_status to CONFIRMED.
     * All steps are wrapped in a single @Transactional method.
     */
    @Transactional
    public BookingResponseDTO createBooking(BookingRequestDTO dto) {
        // Step 1: Verify ticket type exists and is available
        TicketType ticketType = ticketTypeRepository.findById(dto.getTicketTypeId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Ticket type not found with id: " + dto.getTicketTypeId()));

        if (ticketType.getQuantityAvailable() <= 0) {
            throw new BusinessException("Sorry, this ticket type is sold out.");
        }

        // Verify attendee exists
        Attendee attendee = attendeeRepository.findById(dto.getAttendeeId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Attendee not found with id: " + dto.getAttendeeId()));

        // Step 2: Check attendee has not already booked this ticket type
        if (bookingRepository.existsByAttendeeAttendeeIdAndTicketTypeTicketTypeId(
                attendee.getAttendeeId(), ticketType.getTicketTypeId())) {
            throw new BusinessException("You have already booked this ticket type.");
        }

        // Step 3: Decrement available quantity
        ticketType.setQuantityAvailable(ticketType.getQuantityAvailable() - 1);
        ticketTypeRepository.save(ticketType);

        // Steps 4-6: Create booking with CONFIRMED status and current timestamp
        Booking booking = Booking.builder()
                .attendee(attendee)
                .ticketType(ticketType)
                .bookingDate(LocalDateTime.now())
                .paymentStatus(PaymentStatus.CONFIRMED)
                .build();

        Booking saved = bookingRepository.save(booking);

        // Step 4: Generate booking reference after getting the auto-generated ID
        String reference = String.format("TKT-%d-%05d",
                saved.getBookingDate().getYear(), saved.getBookingId());
        saved.setBookingReference(reference);
        saved = bookingRepository.save(saved);

        return toResponseDTO(saved);
    }

    /**
     * Cancels a booking and restores the ticket inventory.
     * Both the status update and inventory restore are in the same @Transactional.
     */
    @Transactional
    public BookingResponseDTO cancelBooking(Long bookingId) {
        // Step 1: Verify booking exists and is not already cancelled
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Booking not found with id: " + bookingId));

        if (booking.getPaymentStatus() == PaymentStatus.CANCELLED) {
            throw new BusinessException("This booking has already been cancelled.");
        }

        // Step 2: Mark booking as CANCELLED
        booking.setPaymentStatus(PaymentStatus.CANCELLED);

        // Step 3: Restore ticket inventory
        TicketType ticketType = booking.getTicketType();
        ticketType.setQuantityAvailable(ticketType.getQuantityAvailable() + 1);
        ticketTypeRepository.save(ticketType);

        Booking saved = bookingRepository.save(booking);
        return toResponseDTO(saved);
    }

    /**
     * Calculates total confirmed revenue for an event using a custom @Query.
     */
    @Transactional(readOnly = true)
    public RevenueDTO getEventRevenue(Long eventId) {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Event not found with id: " + eventId));

        BigDecimal revenue = bookingRepository.calculateRevenueByEventId(
                eventId, PaymentStatus.CONFIRMED);

        return RevenueDTO.builder()
                .eventId(event.getEventId())
                .eventTitle(event.getTitle())
                .totalRevenue(revenue != null ? revenue : BigDecimal.ZERO)
                .build();
    }

    private BookingResponseDTO toResponseDTO(Booking booking) {
        return BookingResponseDTO.builder()
                .bookingId(booking.getBookingId())
                .bookingReference(booking.getBookingReference())
                .bookingDate(booking.getBookingDate())
                .paymentStatus(booking.getPaymentStatus().name())
                .attendeeName(booking.getAttendee().getName())
                .eventTitle(booking.getTicketType().getEvent().getTitle())
                .ticketTypeName(booking.getTicketType().getName())
                .price(booking.getTicketType().getPrice())
                .build();
    }
}
