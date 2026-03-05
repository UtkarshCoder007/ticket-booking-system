package com.ticketblitz.ipl.kafka.event;

import java.io.Serializable;
import java.util.List;

public record BookingRequestEvent(
        String bookingId,
        Long matchId,
        List<Long> seatIds,
        Long userId
) implements Serializable {
}
