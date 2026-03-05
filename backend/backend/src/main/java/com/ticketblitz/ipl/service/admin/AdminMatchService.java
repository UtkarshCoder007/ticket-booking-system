package com.ticketblitz.ipl.service.admin;

import com.ticketblitz.ipl.domain.Match;
import com.ticketblitz.ipl.dto.AdminMatchRequest;
import com.ticketblitz.ipl.repository.MatchRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AdminMatchService {

    private final MatchRepository matchRepository;

    public AdminMatchService(MatchRepository matchRepository){
        this.matchRepository = matchRepository;
    }

    public Match createMatch(AdminMatchRequest request){
        Match match = new Match();
        match.setHomeTeam(request.homeTeam());
        match.setAwayTeam(request.awayTeam());
        match.setVenue(request.venue());
        match.setStartTime(request.startTime());
        match.setBookingOpen(true);

        return matchRepository.save(match);
    }

    public List<Match> getAllMatches() {
        return matchRepository.findAll();
    }
}
