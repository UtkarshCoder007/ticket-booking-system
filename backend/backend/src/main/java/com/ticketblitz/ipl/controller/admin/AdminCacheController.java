package com.ticketblitz.ipl.controller.admin;

import com.ticketblitz.ipl.service.SeatCacheService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/cache")
public class AdminCacheController {

    private final SeatCacheService seatCacheService;

    public AdminCacheController(SeatCacheService seatCacheService) {
        this.seatCacheService = seatCacheService;
    }

    @PostMapping("/rebuild/{matchId}")
    public ResponseEntity<?> rebuildCache(
            @PathVariable Long matchId
    ) {

        seatCacheService.rebuildCacheForMatch(matchId);

        return ResponseEntity.ok(
                "Cache rebuilt for match " + matchId
        );
    }

    @PostMapping("/rebuild-all")
    public ResponseEntity<?> rebuildAll() {

        seatCacheService.rebuildAllCaches();

        return ResponseEntity.ok("Cache rebuilt for all matches");
    }

}
