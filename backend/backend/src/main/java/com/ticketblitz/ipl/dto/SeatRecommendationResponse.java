package com.ticketblitz.ipl.dto;

import java.util.List;

public record SeatRecommendationResponse(
        String bookingId,
        Long matchId,
        String category,
        int requestedSeats,
        List<SeatInfo> seatIds,
        String status,
        long expiresInSeconds
) {
}
