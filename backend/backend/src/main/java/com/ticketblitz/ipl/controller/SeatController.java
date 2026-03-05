package com.ticketblitz.ipl.controller;

import com.ticketblitz.ipl.dto.SeatAvailabilityResponse;
import com.ticketblitz.ipl.service.SeatAvailabilityService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/matches")
public class SeatController {
    private final SeatAvailabilityService seatAvailabilityService;

    public SeatController(SeatAvailabilityService seatAvailabilityService){
        this.seatAvailabilityService = seatAvailabilityService;
    }
    @GetMapping("/{matchId}/seats")
    public List<SeatAvailabilityResponse> getSeats(@PathVariable Long matchId){
        return seatAvailabilityService.getSeatsForMatch(matchId);
    }
}
