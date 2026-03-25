package com.cpsc449.ticketing.repository;

import com.cpsc449.ticketing.entity.Event;
import com.cpsc449.ticketing.entity.EventStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EventRepository extends JpaRepository<Event, Long> {

    // Fetch upcoming events with their organizer and venue eagerly to avoid N+1
    @Query("SELECT DISTINCT e FROM Event e " +
           "JOIN FETCH e.organizer " +
           "JOIN FETCH e.venue " +
           "LEFT JOIN FETCH e.ticketTypes " +
           "WHERE e.status = :status")
    List<Event> findByStatusWithDetails(@Param("status") EventStatus status);

    // Fetch a single event with all related data
    @Query("SELECT e FROM Event e " +
           "JOIN FETCH e.organizer " +
           "JOIN FETCH e.venue " +
           "LEFT JOIN FETCH e.ticketTypes " +
           "WHERE e.eventId = :id")
    Optional<Event> findByIdWithDetails(@Param("id") Long id);
}
