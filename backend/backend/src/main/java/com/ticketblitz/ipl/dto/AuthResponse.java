package com.ticketblitz.ipl.dto;


public record AuthResponse(
        String token,
        String username
) {
}
