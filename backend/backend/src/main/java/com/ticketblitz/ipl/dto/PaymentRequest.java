package com.ticketblitz.ipl.dto;

import java.util.List;

public record PaymentRequest(
        String bookingId,
        Long matchId,
        List<Long> seatIds,
        Long userId,
        Double amount
) {
}
