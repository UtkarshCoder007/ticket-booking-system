package com.ticketblitz.ipl.dto;

import java.util.List;

public record SeatHoldRequest(
        Long matchId,
        List<Long> seatIds,
        Long userId
) {
}
