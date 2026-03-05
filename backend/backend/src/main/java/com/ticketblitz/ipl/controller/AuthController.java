package com.ticketblitz.ipl.controller;

import com.ticketblitz.ipl.dto.AuthRequest;
import com.ticketblitz.ipl.service.AuthService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthService authService;

    public AuthController(AuthService authService){
        this.authService = authService;
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody AuthRequest request){
        try{
            return ResponseEntity.ok(authService.register(request));
        }
        catch (IllegalStateException e){
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody AuthRequest request){
        try{
            return ResponseEntity.ok(authService.login(request));
        }
        catch (IllegalStateException e){
            return ResponseEntity.status(401).body(e.getMessage());
        }
    }
}
