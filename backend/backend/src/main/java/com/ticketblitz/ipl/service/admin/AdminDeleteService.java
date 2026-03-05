package com.ticketblitz.ipl.service.admin;

import com.ticketblitz.ipl.exception.ResourceNotFoundException;
import com.ticketblitz.ipl.repository.MatchRepository;
import com.ticketblitz.ipl.repository.SeatRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

@Service
public class AdminDeleteService {

    private final MatchRepository matchRepository;
    private final SeatRepository seatRepository;

    public AdminDeleteService(MatchRepository matchRepository, SeatRepository seatRepository){
        this.matchRepository = matchRepository;
        this.seatRepository = seatRepository;
    }

    @Transactional
    public void deleteSeatsForMatch(Long matchId){
        if(!matchRepository.existsById(matchId)){
            throw new ResourceNotFoundException("Match Not Found");
        }
        seatRepository.deleteByMatch_Id(matchId);
    }

    @Transactional
    public void deleteMatch(Long matchId){
        if(!matchRepository.existsById(matchId)){
            throw new ResourceNotFoundException("Match not found");
        }

        seatRepository.deleteByMatch_Id(matchId);
        matchRepository.deleteById(matchId);
    }
}
