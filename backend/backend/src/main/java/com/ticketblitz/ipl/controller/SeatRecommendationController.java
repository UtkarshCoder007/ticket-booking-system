package com.ticketblitz.ipl.controller;

import com.ticketblitz.ipl.dto.SeatRecommendationRequest;
import com.ticketblitz.ipl.dto.SeatRecommendationResponse;
import com.ticketblitz.ipl.security.JwtUtil;
import com.ticketblitz.ipl.service.SeatRecommendationService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/seats")
public class SeatRecommendationController {

    private final SeatRecommendationService recommendationService;
    private final JwtUtil jwtUtil;

    public SeatRecommendationController(
            SeatRecommendationService recommendationService,
            JwtUtil jwtUtil
    ) {
        this.recommendationService = recommendationService;
        this.jwtUtil = jwtUtil;
    }

    @PostMapping("/recommend")
    public ResponseEntity<?> recommendSeats(
            @RequestBody SeatRecommendationRequest request,
            @RequestHeader("Authorization") String token
    ) {

        Long userId = jwtUtil.extractUserId(token.substring(7));

        SeatRecommendationResponse allocation =
                recommendationService.allocateSeats(
                        request.matchId(),
                        request.category(),
                        request.seatCount(),
                        userId
                );

        if (allocation.seatIds().isEmpty()) {
            return ResponseEntity.ok(allocation);
        }

        String bookingId = UUID.randomUUID().toString();

        SeatRecommendationResponse response =
                new SeatRecommendationResponse(
                        bookingId,
                        allocation.matchId(),
                        allocation.category(),
                        allocation.requestedSeats(),
                        allocation.seatIds(),
                        "HELD",
                        300
                );

        return ResponseEntity.ok(response);
    }
}
