package com.ticketblitz.ipl.repository;

import com.ticketblitz.ipl.domain.Match;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MatchRepository extends JpaRepository<Match, Long> {
}
