package com.ticketblitz.ipl.controller;

import com.ticketblitz.ipl.dto.BookingRequest;
import com.ticketblitz.ipl.dto.PaymentResponse;
import com.ticketblitz.ipl.dto.ReceiptRequest;
import com.ticketblitz.ipl.kafka.event.BookingRequestEvent;
import com.ticketblitz.ipl.kafka.producer.BookingProducer;
import com.ticketblitz.ipl.security.JwtUtil;
import com.ticketblitz.ipl.service.BookingService;
import com.ticketblitz.ipl.service.SeatHoldService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import io.jsonwebtoken.JwtException;

import java.util.List;

@RestController
@RequestMapping("/api/bookings")
public class BookingController {

    private final SeatHoldService seatHoldService;
    private final BookingProducer bookingProducer;
    private final JwtUtil jwtUtil;
    private final BookingService bookingService;

    public BookingController(
            SeatHoldService seatHoldService,
            BookingProducer bookingProducer,
            JwtUtil jwtUtil,
            BookingService bookingService
    ){
        this.seatHoldService = seatHoldService;
        this.bookingProducer = bookingProducer;
        this.jwtUtil = jwtUtil;
        this.bookingService = bookingService;
    }

    @PostMapping("/confirm")
    public ResponseEntity<?> confirmBooking(
            @RequestBody BookingRequest request,
            @RequestHeader("Authorization") String token
    ) {
        if (request.paymentId() == null || !request.paymentId().startsWith("TXN_")) {
            return ResponseEntity.badRequest().body("Invalid or missing Payment ID.");
        }

        // Validate Authorization header
        if (token == null || !token.startsWith("Bearer ")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Missing or invalid Authorization header.");
        }

        try {
            Long userId = jwtUtil.extractUserId(token.substring(7));

            seatHoldService.validateSeatOwnership(request.seatIds(), userId);

            bookingProducer.sendBookingRequest(
                    new BookingRequestEvent(request.bookingId(), request.matchId(), request.seatIds(), userId)
            );

            return ResponseEntity.status(HttpStatus.ACCEPTED).body(new PaymentResponse(
                    request.paymentId(),
                    request.bookingId(),
                    request.matchId(),
                    request.seatIds(),
                    "BOOKING_PROCESSING"
            ));

        } catch (IllegalStateException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (JwtException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid or expired token.");
        } catch (Exception e) {
            // Log the exception if a logger is available; return 500 with generic message
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Internal server error: " + e.getMessage());
        }
    }

    // -------- Receipt Endpoint --------
    @PostMapping("/receipt")
    public ResponseEntity<?> getReceipt(@RequestBody ReceiptRequest request) {
        return ResponseEntity.ok(
                bookingService.buildReceipt(
                        request.bookingId(),
                        request.paymentId(),
                        request.matchId(),
                        request.seatIds()
                )
        );
    }
}
