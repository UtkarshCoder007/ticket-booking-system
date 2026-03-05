package com.ticketblitz.ipl.dto;

import java.math.BigDecimal;
import java.util.List;

public record RecommendedSeatResponse(
        String row,
        String category,
        BigDecimal price,
        List<SeatInfo> seats
) {
    public record SeatInfo(Long seatId, int seatNumber){}
}
