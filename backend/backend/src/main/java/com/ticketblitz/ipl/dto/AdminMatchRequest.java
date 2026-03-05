package com.ticketblitz.ipl.dto;

import java.time.LocalDateTime;

public record AdminMatchRequest(
        String homeTeam,
        String awayTeam,
        String venue,
        LocalDateTime startTime
) {
}
