package com.ticketblitz.ipl.dto;

import java.util.List;

/**
 * Response returned by booking confirm endpoint when request is accepted for processing.
 */
public record BookingResponse(
        String bookingId,
        List<Long> seatIds,
        String status
) {
}
