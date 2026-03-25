package com.cpsc449.ticketing.repository;

import com.cpsc449.ticketing.entity.Attendee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AttendeeRepository extends JpaRepository<Attendee, Long> {

    boolean existsByEmail(String email);
}
