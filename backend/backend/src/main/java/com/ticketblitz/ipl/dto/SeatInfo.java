package com.ticketblitz.ipl.dto;

public record SeatInfo(
        Long seatId,
        String row,
        int seatNumber
) {
}
