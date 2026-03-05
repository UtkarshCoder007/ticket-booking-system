package com.ticketblitz.ipl.controller.admin;

import com.ticketblitz.ipl.dto.admin.SeatLayoutRequest;
import com.ticketblitz.ipl.service.admin.AdminSeatService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/matches")
public class AdminSeatController {

    private final AdminSeatService adminSeatService;

    public AdminSeatController(AdminSeatService adminSeatService){
        this.adminSeatService = adminSeatService;
    }

    @PostMapping("/{matchId}/seats")
    public ResponseEntity<?> generateSeats(@PathVariable Long matchId, @RequestBody SeatLayoutRequest request){
        adminSeatService.generateSeatsForMatch(matchId, request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body("Seats generated successfully");
    }
}
