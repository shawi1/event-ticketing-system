package com.cpsc449.ticketing.controller;

import com.cpsc449.ticketing.dto.AttendeeBookingsDTO;
import com.cpsc449.ticketing.dto.AttendeeRequestDTO;
import com.cpsc449.ticketing.dto.AttendeeResponseDTO;
import com.cpsc449.ticketing.service.AttendeeService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/attendees")
@RequiredArgsConstructor
public class AttendeeController {

    private final AttendeeService attendeeService;

    // POST /api/attendees — Register a new attendee (email must be unique)
    @PostMapping
    public ResponseEntity<AttendeeResponseDTO> registerAttendee(@RequestBody AttendeeRequestDTO dto) {
        AttendeeResponseDTO response = attendeeService.registerAttendee(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // GET /api/attendees/{id}/bookings — Get all bookings for an attendee
    @GetMapping("/{id}/bookings")
    public ResponseEntity<AttendeeBookingsDTO> getAttendeeBookings(@PathVariable Long id) {
        return ResponseEntity.ok(attendeeService.getAttendeeBookings(id));
    }
}
