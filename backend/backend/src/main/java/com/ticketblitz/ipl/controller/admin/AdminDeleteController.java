package com.ticketblitz.ipl.controller.admin;

import com.ticketblitz.ipl.service.admin.AdminDeleteService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin")
public class AdminDeleteController {

    private final AdminDeleteService adminDeleteService;

    public AdminDeleteController(AdminDeleteService adminDeleteService){
        this.adminDeleteService = adminDeleteService;
    }

    @DeleteMapping("/matches/{matchId}/seats")
    public ResponseEntity<?> deleteSeats(@PathVariable Long matchId){
        adminDeleteService.deleteSeatsForMatch(matchId);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/matches/{matchId}")
    public ResponseEntity<?> deleteMatch(@PathVariable Long matchId){
        adminDeleteService.deleteMatch(matchId);
        return ResponseEntity.noContent().build();
    }
}
