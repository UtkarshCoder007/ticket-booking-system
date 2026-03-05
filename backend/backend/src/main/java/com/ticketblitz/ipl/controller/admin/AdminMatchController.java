package com.ticketblitz.ipl.controller.admin;

import com.ticketblitz.ipl.domain.Match;
import com.ticketblitz.ipl.dto.AdminMatchRequest;
import com.ticketblitz.ipl.service.admin.AdminMatchService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/matches")
public class AdminMatchController {
    private final AdminMatchService adminMatchService;

    public AdminMatchController(AdminMatchService adminMatchService){
        this.adminMatchService = adminMatchService;
    }

    @PostMapping
    public Match createMatch(@RequestBody AdminMatchRequest request){
        return adminMatchService.createMatch(request);
    }

    @GetMapping
    public List<Match> getAllMatches() {
        return adminMatchService.getAllMatches();
    }
}
