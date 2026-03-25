package com.cpsc449.ticketing.dto;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class EventRequestDTO {
    private String title;
    private String description;
    private LocalDateTime eventDate;
    private Long organizerId;
    private Long venueId;
    private List<TicketTypeRequestDTO> ticketTypes;
}
