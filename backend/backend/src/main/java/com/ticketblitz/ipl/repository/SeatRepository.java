package com.ticketblitz.ipl.repository;

import com.ticketblitz.ipl.domain.BookingStatus;
import com.ticketblitz.ipl.domain.Seat;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface SeatRepository extends JpaRepository<Seat, Long> {

    // Match is a relation on Seat; use property path match.id
    List<Seat> findByMatch_Id(Long matchId);

    boolean existsByMatch_Id(Long matchId);

    void deleteByMatch_Id(Long matchId);

    long countByMatch_Id(Long matchId);

    @Query("select s from Seat s where s.match.id = :matchId and s.status = :status")
    List<Seat> findMatchByIdAndStatus(@Param("matchId") Long matchId, @Param("status") BookingStatus status);
}
