package com.cpsc449.ticketing.controller;

import com.cpsc449.ticketing.dto.EventRequestDTO;
import com.cpsc449.ticketing.dto.EventResponseDTO;
import com.cpsc449.ticketing.dto.RevenueDTO;
import com.cpsc449.ticketing.service.BookingService;
import com.cpsc449.ticketing.service.EventService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/events")
@RequiredArgsConstructor
public class EventController {

    private final EventService eventService;
    private final BookingService bookingService;

    // POST /api/events — Create a new event (returns 201 Created)
    @PostMapping
    public ResponseEntity<EventResponseDTO> createEvent(@RequestBody EventRequestDTO dto) {
        EventResponseDTO response = eventService.createEvent(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // GET /api/events — List all upcoming events (status = UPCOMING)
    @GetMapping
    public ResponseEntity<List<EventResponseDTO>> getUpcomingEvents() {
        return ResponseEntity.ok(eventService.getUpcomingEvents());
    }

    // GET /api/events/{id} — Get event details with ticket types
    @GetMapping("/{id}")
    public ResponseEntity<EventResponseDTO> getEventById(@PathVariable Long id) {
        return ResponseEntity.ok(eventService.getEventById(id));
    }

    // GET /api/events/{id}/revenue — Get total confirmed revenue for an event
    @GetMapping("/{id}/revenue")
    public ResponseEntity<RevenueDTO> getEventRevenue(@PathVariable Long id) {
        return ResponseEntity.ok(bookingService.getEventRevenue(id));
    }
}
