package com.cpsc449.ticketing.service;

import com.cpsc449.ticketing.dto.VenueRequestDTO;
import com.cpsc449.ticketing.dto.VenueResponseDTO;
import com.cpsc449.ticketing.entity.Venue;
import com.cpsc449.ticketing.repository.VenueRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class VenueService {

    private final VenueRepository venueRepository;

    @Transactional
    public VenueResponseDTO createVenue(VenueRequestDTO dto) {
        Venue venue = Venue.builder()
                .name(dto.getName())
                .address(dto.getAddress())
                .city(dto.getCity())
                .totalCapacity(dto.getTotalCapacity())
                .build();

        Venue saved = venueRepository.save(venue);
        return toDTO(saved);
    }

    private VenueResponseDTO toDTO(Venue venue) {
        return VenueResponseDTO.builder()
                .venueId(venue.getVenueId())
                .name(venue.getName())
                .address(venue.getAddress())
                .city(venue.getCity())
                .totalCapacity(venue.getTotalCapacity())
                .build();
    }
}
