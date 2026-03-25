package com.cpsc449.ticketing.dto;

import lombok.Data;

@Data
public class BookingRequestDTO {
    private Long attendeeId;
    private Long ticketTypeId;
}
