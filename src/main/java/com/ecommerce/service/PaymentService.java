package com.ecommerce.service;

import com.ecommerce.domain.*;
import com.ecommerce.dto.Dtos.*;
import com.ecommerce.exception.ResourceNotFoundException;
import com.ecommerce.exception.UnprocessableEntityException;
import com.ecommerce.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;

@Service
@Transactional
public class PaymentService {

    private final PaymentRepository paymentRepo;
    private final OrderRepository orderRepo;
    private final WalletRepository walletRepo;

    public PaymentService(PaymentRepository paymentRepo, OrderRepository orderRepo,
                          WalletRepository walletRepo) {
        this.paymentRepo = paymentRepo;
        this.orderRepo = orderRepo;
        this.walletRepo = walletRepo;
    }

    public PaymentResponse processPayment(String memberId, PaymentRequest req) {
        Order order = orderRepo.findById(req.orderId())
                .filter(o -> o.getMemberId().equals(memberId))
                .orElseThrow(() -> new ResourceNotFoundException("Order not found: " + req.orderId()));

        if (order.getStatus() != OrderStatus.CONFIRMED) {
            throw new UnprocessableEntityException("Order must be CONFIRMED before payment");
        }

        // Deduct from wallet if wallet payment type
        if ("wallet".equals(req.method().type())) {
            Wallet wallet = walletRepo.findByMemberId(memberId)
                    .orElseThrow(() -> new UnprocessableEntityException("No wallet found"));
            BigDecimal needed = order.getTotal().getAmount();
            if (wallet.getBalance().compareTo(needed) < 0) {
                throw new UnprocessableEntityException("Insufficient wallet balance");
            }
            wallet.setBalance(wallet.getBalance().subtract(needed));
            walletRepo.save(wallet);
        }

        Payment payment = Payment.builder()
                .orderId(req.orderId())
                .status(PaymentStatus.COMPLETED)
                .amount(order.getTotal())
                .paymentType(req.method().type())
                .gatewayId(req.gatewayId())
                .gatewayReference("GW-" + System.currentTimeMillis())
                .paidAt(Instant.now())
                .build();
        payment = paymentRepo.save(payment);

        order.setPaymentId(payment.getId());
        order.setStatus(OrderStatus.PROCESSING);
        orderRepo.save(order);

        return Mapper.payment(payment);
    }

    @Transactional(readOnly = true)
    public PaymentResponse getPayment(String paymentId) {
        return paymentRepo.findById(paymentId)
                .map(Mapper::payment)
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found: " + paymentId));
    }

    public RefundResponse refund(String memberId, String paymentId, RefundRequest req) {
        Payment payment = paymentRepo.findById(paymentId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found: " + paymentId));

        payment.setStatus(PaymentStatus.REFUNDED);
        paymentRepo.save(payment);

        return new RefundResponse(
                "ref-" + paymentId,
                paymentId,
                "completed",
                req.amount(),
                Instant.now());
    }

    @Transactional(readOnly = true)
    public WalletResponse getWallet(String memberId) {
        Wallet wallet = walletRepo.findByMemberId(memberId)
                .orElseThrow(() -> new ResourceNotFoundException("Wallet not found for member: " + memberId));
        MoneyDto balance = new MoneyDto(wallet.getBalance(), wallet.getCurrency());
        int pts = wallet.getGiftPoints() != null ? wallet.getGiftPoints() : 0;
        MoneyDto pointsValue = new MoneyDto(
                BigDecimal.valueOf(pts).movePointLeft(2), wallet.getCurrency());
        return new WalletResponse(balance, pts, pointsValue);
    }
}
