package com.ticketblitz.ipl.service;

import com.ticketblitz.ipl.domain.User;
import com.ticketblitz.ipl.dto.AuthRequest;
import com.ticketblitz.ipl.dto.AuthResponse;
import com.ticketblitz.ipl.repository.UserRepository;
import com.ticketblitz.ipl.security.JwtUtil;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private JwtUtil jwtUtil;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtUtil jwtUtil){
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    }

    public AuthResponse register(AuthRequest request){
        if (userRepository.findByUsername(request.username()).isPresent()){
            throw new IllegalStateException("Username already taken");
        }

        User user = new User();
        user.setUsername(request.username());
        user.setPassword(passwordEncoder.encode(request.password()));
        user.setRole("USER");
        userRepository.save(user);
        String token = jwtUtil.generateToken(user.getId(), user.getUsername(), user.getRole());
        return new AuthResponse(token, user.getUsername());
    }

    public AuthResponse login(AuthRequest request){
        User user = userRepository.findByUsername(request.username())
                .orElseThrow(() -> new IllegalStateException("User not found."));

        if (!passwordEncoder.matches(request.password(), user.getPassword())){
            throw new IllegalStateException("Invalid credentials");
        }

        String token = jwtUtil.generateToken(user.getId(), user.getUsername(), user.getRole());
        return new AuthResponse(token, user.getUsername());
    }
}
