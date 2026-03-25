package com.cpsc449.ticketing.service;

import com.cpsc449.ticketing.dto.*;
import com.cpsc449.ticketing.entity.*;
import com.cpsc449.ticketing.exception.ResourceNotFoundException;
import com.cpsc449.ticketing.repository.EventRepository;
import com.cpsc449.ticketing.repository.OrganizerRepository;
import com.cpsc449.ticketing.repository.VenueRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class EventService {

    private final EventRepository eventRepository;
    private final OrganizerRepository organizerRepository;
    private final VenueRepository venueRepository;

    @Transactional
    public EventResponseDTO createEvent(EventRequestDTO dto) {
        Organizer organizer = organizerRepository.findById(dto.getOrganizerId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Organizer not found with id: " + dto.getOrganizerId()));

        Venue venue = venueRepository.findById(dto.getVenueId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Venue not found with id: " + dto.getVenueId()));

        Event event = Event.builder()
                .title(dto.getTitle())
                .description(dto.getDescription())
                .eventDate(dto.getEventDate())
                .status(EventStatus.UPCOMING)
                .organizer(organizer)
                .venue(venue)
                .build();

        // Save event first to get the generated ID
        Event savedEvent = eventRepository.save(event);

        // Create and attach ticket types if provided
        if (dto.getTicketTypes() != null && !dto.getTicketTypes().isEmpty()) {
            List<TicketType> ticketTypes = dto.getTicketTypes().stream()
                    .map(ttDto -> TicketType.builder()
                            .name(ttDto.getName())
                            .price(ttDto.getPrice())
                            .quantityAvailable(ttDto.getQuantityAvailable())
                            .event(savedEvent)
                            .build())
                    .collect(Collectors.toList());

            savedEvent.getTicketTypes().addAll(ticketTypes);
            eventRepository.save(savedEvent); // cascade saves ticket types
        }

        return toResponseDTO(savedEvent);
    }

    @Transactional(readOnly = true)
    public List<EventResponseDTO> getUpcomingEvents() {
        return eventRepository.findByStatusWithDetails(EventStatus.UPCOMING)
                .stream()
                .map(this::toResponseDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public EventResponseDTO getEventById(Long id) {
        Event event = eventRepository.findByIdWithDetails(id)
                .orElseThrow(() -> new ResourceNotFoundException("Event not found with id: " + id));
        return toResponseDTO(event);
    }

    private EventResponseDTO toResponseDTO(Event event) {
        List<TicketTypeDTO> ticketTypeDTOs = event.getTicketTypes() == null
                ? new ArrayList<>()
                : event.getTicketTypes().stream()
                        .map(tt -> new TicketTypeDTO(
                                tt.getTicketTypeId(),
                                tt.getName(),
                                tt.getPrice(),
                                tt.getQuantityAvailable()))
                        .collect(Collectors.toList());

        return EventResponseDTO.builder()
                .eventId(event.getEventId())
                .title(event.getTitle())
                .description(event.getDescription())
                .eventDate(event.getEventDate())
                .status(event.getStatus().name())
                .organizerName(event.getOrganizer().getName())
                .venueName(event.getVenue().getName())
                .ticketTypes(ticketTypeDTOs)
                .build();
    }
}
