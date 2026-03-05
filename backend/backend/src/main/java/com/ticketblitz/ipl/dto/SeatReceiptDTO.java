package com.ticketblitz.ipl.dto;

import java.math.BigDecimal;

public record SeatReceiptDTO(
        String row,
        int seatNumber,
        String category,
        BigDecimal price
) {
}
