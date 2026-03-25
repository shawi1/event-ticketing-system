package com.cpsc449.ticketing.service;

import com.cpsc449.ticketing.dto.AttendeeBookingsDTO;
import com.cpsc449.ticketing.dto.AttendeeRequestDTO;
import com.cpsc449.ticketing.dto.AttendeeResponseDTO;
import com.cpsc449.ticketing.dto.BookingResponseDTO;
import com.cpsc449.ticketing.entity.Attendee;
import com.cpsc449.ticketing.entity.Booking;
import com.cpsc449.ticketing.exception.BusinessException;
import com.cpsc449.ticketing.exception.ResourceNotFoundException;
import com.cpsc449.ticketing.repository.AttendeeRepository;
import com.cpsc449.ticketing.repository.BookingRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AttendeeService {

    private final AttendeeRepository attendeeRepository;
    private final BookingRepository bookingRepository;

    @Transactional
    public AttendeeResponseDTO registerAttendee(AttendeeRequestDTO dto) {
        if (attendeeRepository.existsByEmail(dto.getEmail())) {
            throw new BusinessException("An attendee with this email already exists.");
        }

        Attendee attendee = Attendee.builder()
                .name(dto.getName())
                .email(dto.getEmail())
                .build();

        Attendee saved = attendeeRepository.save(attendee);
        return toDTO(saved);
    }

    @Transactional(readOnly = true)
    public AttendeeBookingsDTO getAttendeeBookings(Long attendeeId) {
        Attendee attendee = attendeeRepository.findById(attendeeId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Attendee not found with id: " + attendeeId));

        List<Booking> bookings = bookingRepository.findByAttendeeIdWithDetails(attendeeId);

        List<BookingResponseDTO> bookingDTOs = bookings.stream()
                .map(this::toBookingResponseDTO)
                .collect(Collectors.toList());

        return AttendeeBookingsDTO.builder()
                .attendeeId(attendee.getAttendeeId())
                .attendeeName(attendee.getName())
                .attendeeEmail(attendee.getEmail())
                .bookings(bookingDTOs)
                .build();
    }

    private BookingResponseDTO toBookingResponseDTO(Booking booking) {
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

    private AttendeeResponseDTO toDTO(Attendee attendee) {
        return AttendeeResponseDTO.builder()
                .attendeeId(attendee.getAttendeeId())
                .name(attendee.getName())
                .email(attendee.getEmail())
                .build();
    }
}
