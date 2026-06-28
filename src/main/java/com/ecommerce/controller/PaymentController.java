package com.ecommerce.controller;

import com.ecommerce.dto.Dtos.*;
import com.ecommerce.service.PaymentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@Tag(name = "Payments", description = "Payment processing, refunds, gift & wallet")
@SecurityRequirement(name = "bearerAuth")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @PostMapping("/payments")
    @Operation(summary = "Process payment for an order")
    public ResponseEntity<PaymentResponse> processPayment(@AuthenticationPrincipal String memberId,
                                                           @RequestBody PaymentRequest req) {
        return ResponseEntity.ok(paymentService.processPayment(memberId, req));
    }

    @GetMapping("/payments/{paymentId}")
    @Operation(summary = "Get payment details")
    public ResponseEntity<PaymentResponse> getPayment(@PathVariable String paymentId) {
        return ResponseEntity.ok(paymentService.getPayment(paymentId));
    }

    @PostMapping("/payments/{paymentId}/refund")
    @Operation(summary = "Initiate a refund")
    public ResponseEntity<RefundResponse> refund(@AuthenticationPrincipal String memberId,
                                                  @PathVariable String paymentId,
                                                  @RequestBody RefundRequest req) {
        return ResponseEntity.ok(paymentService.refund(memberId, paymentId, req));
    }

    @GetMapping("/wallet")
    @Operation(summary = "Get wallet balance and gift points")
    public ResponseEntity<WalletResponse> getWallet(@AuthenticationPrincipal String memberId) {
        return ResponseEntity.ok(paymentService.getWallet(memberId));
    }
}
