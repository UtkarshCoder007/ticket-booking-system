package com.ticketblitz.ipl.controller;

import com.ticketblitz.ipl.dto.SeatHoldRequest;
import com.ticketblitz.ipl.dto.SeatHoldResponse;
import com.ticketblitz.ipl.security.JwtUtil;
import com.ticketblitz.ipl.service.SeatHoldService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/seats")
public class SeatHoldController {

    private final SeatHoldService seatHoldService;
    private final JwtUtil jwtUtil;

    public SeatHoldController(SeatHoldService seatHoldService, JwtUtil jwtUtil){
        this.seatHoldService = seatHoldService;
        this.jwtUtil = jwtUtil;
    }

    @PostMapping("/hold")
    public ResponseEntity<?> holdSeats(@RequestBody SeatHoldRequest request, @RequestHeader("Authorization") String token) {

        try {
            Long userId = jwtUtil.extractUserId(token.substring(7));

            seatHoldService.holdSeatsAtomic(
                    request.seatIds(),
                    request.matchId(),
                    userId
            );

            String bookingId = "BK_" + UUID.randomUUID()
                    .toString()
                    .substring(0, 8)
                    .toUpperCase();

            SeatHoldResponse response = new SeatHoldResponse(
                    bookingId,
                    request.seatIds(),
                    "HELD",
                    300
            );

            return ResponseEntity.status(HttpStatus.CREATED).body(response);

        } catch (IllegalStateException e) {
            return ResponseEntity
                    .status(HttpStatus.CONFLICT)
                    .body(e.getMessage());
        }
    }
}
