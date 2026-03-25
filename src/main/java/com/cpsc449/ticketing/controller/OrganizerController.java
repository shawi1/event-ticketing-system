package com.cpsc449.ticketing.controller;

import com.cpsc449.ticketing.dto.OrganizerRequestDTO;
import com.cpsc449.ticketing.dto.OrganizerResponseDTO;
import com.cpsc449.ticketing.service.OrganizerService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/organizers")
@RequiredArgsConstructor
public class OrganizerController {

    private final OrganizerService organizerService;

    @PostMapping
    public ResponseEntity<OrganizerResponseDTO> createOrganizer(@RequestBody OrganizerRequestDTO dto) {
        OrganizerResponseDTO response = organizerService.createOrganizer(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}
