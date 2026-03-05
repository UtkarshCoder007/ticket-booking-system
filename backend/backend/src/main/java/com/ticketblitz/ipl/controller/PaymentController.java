package com.ticketblitz.ipl.controller;

import com.ticketblitz.ipl.dto.PaymentRequest;
import com.ticketblitz.ipl.dto.PaymentResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    @PostMapping("/process")
    public ResponseEntity<?> processPayment(
            @RequestBody PaymentRequest request
    ) {
        try {

            Thread.sleep(1500);

            String paymentId =
                    "TXN_" + UUID.randomUUID()
                            .toString()
                            .substring(0, 8)
                            .toUpperCase();

            return ResponseEntity.ok(
                    new PaymentResponse(
                            paymentId,
                            request.bookingId(),
                            request.matchId(),
                            request.seatIds(),
                            "Payment processed successfully."
                    )
            );

        } catch (InterruptedException e) {
            return ResponseEntity.internalServerError()
                    .body("Payment Timeout");
        }
    }
}
