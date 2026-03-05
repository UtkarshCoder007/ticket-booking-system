package com.ticketblitz.ipl.service;

import com.ticketblitz.ipl.dto.SeatAvailabilityResponse;
import com.ticketblitz.ipl.repository.SeatRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SeatService {
    private final SeatRepository seatRepository;

    public SeatService(SeatRepository seatRepository){
        this.seatRepository = seatRepository;
    }

    public List<SeatAvailabilityResponse> getSeatsForMatch(Long matchId){
        return seatRepository.findByMatch_Id(matchId)
                .stream()
                .map(seat -> {
                    String status = seat.getStatus() != null
                            ? seat.getStatus().name()
                            : "UNKNOWN";

                    return new SeatAvailabilityResponse(
                            seat.getId(),
                            seat.getRowLabel(),
                            seat.getSeatNumber(),
                            seat.getCategory(),
                            seat.getPrice(),
                            status
                    );
                })
                .toList();
    }
}
