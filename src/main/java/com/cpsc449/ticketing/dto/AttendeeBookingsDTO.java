package com.cpsc449.ticketing.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AttendeeBookingsDTO {
    private Long attendeeId;
    private String attendeeName;
    private String attendeeEmail;
    private List<BookingResponseDTO> bookings;
}
