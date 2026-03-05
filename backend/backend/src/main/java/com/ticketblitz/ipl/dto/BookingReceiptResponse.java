package com.ticketblitz.ipl.dto;

import java.math.BigDecimal;
import java.util.List;

public record BookingReceiptResponse(
        String bookingId,
        String paymentId,
        MatchReceiptDTO match,
        List<SeatReceiptDTO> seats,
        BigDecimal totalAmount
) {
}
