package com.ticketblitz.ipl.dto;

import java.util.List;

public record PaymentResponse(
        String paymentId,
        String bookingId,
        Long matchId,
        List<Long> seatIds,
        String message
) {
}
