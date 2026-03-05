package com.ticketblitz.ipl.dto;

import java.time.LocalDateTime;

public record MatchReceiptDTO(
        String matchName,
        String venue,
        LocalDateTime startTime
) {
}
