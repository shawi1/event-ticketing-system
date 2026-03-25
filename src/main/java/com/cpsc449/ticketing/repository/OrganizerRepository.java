package com.cpsc449.ticketing.repository;

import com.cpsc449.ticketing.entity.Organizer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface OrganizerRepository extends JpaRepository<Organizer, Long> {

    boolean existsByEmail(String email);
}
