package com.ticketblitz.ipl.dto;


public record AuthRequest(
        String username,
        String password
) {
}
