package com.cpsc449.ticketing.service;

import com.cpsc449.ticketing.dto.OrganizerRequestDTO;
import com.cpsc449.ticketing.dto.OrganizerResponseDTO;
import com.cpsc449.ticketing.entity.Organizer;
import com.cpsc449.ticketing.exception.BusinessException;
import com.cpsc449.ticketing.repository.OrganizerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class OrganizerService {

    private final OrganizerRepository organizerRepository;

    @Transactional
    public OrganizerResponseDTO createOrganizer(OrganizerRequestDTO dto) {
        if (organizerRepository.existsByEmail(dto.getEmail())) {
            throw new BusinessException("An organizer with this email already exists.");
        }

        Organizer organizer = Organizer.builder()
                .name(dto.getName())
                .email(dto.getEmail())
                .phone(dto.getPhone())
                .build();

        Organizer saved = organizerRepository.save(organizer);
        return toDTO(saved);
    }

    private OrganizerResponseDTO toDTO(Organizer organizer) {
        return OrganizerResponseDTO.builder()
                .organizerId(organizer.getOrganizerId())
                .name(organizer.getName())
                .email(organizer.getEmail())
                .phone(organizer.getPhone())
                .build();
    }
}
