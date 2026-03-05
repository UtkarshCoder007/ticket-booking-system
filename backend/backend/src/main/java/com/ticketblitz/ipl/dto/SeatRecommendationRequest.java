package com.ticketblitz.ipl.dto;

public record SeatRecommendationRequest(
        Long matchId,
        String category,
        int seatCount
) {
}
