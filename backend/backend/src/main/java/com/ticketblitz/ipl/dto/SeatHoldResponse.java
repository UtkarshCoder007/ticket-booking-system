package com.ticketblitz.ipl.dto;

import java.util.List;

public record SeatHoldResponse(
        String bookingId,
        List<Long> seatIds,
        String status,
        long expiresInSeconds
) {
}
