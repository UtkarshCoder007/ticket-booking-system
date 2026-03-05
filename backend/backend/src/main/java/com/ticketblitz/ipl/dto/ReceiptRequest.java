package com.ticketblitz.ipl.dto;

import java.util.List;

public record ReceiptRequest(
        String bookingId,
        String paymentId,
        Long matchId,
        List<Long> seatIds
) {
}
