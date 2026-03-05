package com.ticketblitz.ipl.repository;

import com.ticketblitz.ipl.domain.Booking;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BookingRepository extends JpaRepository<Booking, Long> {
}
