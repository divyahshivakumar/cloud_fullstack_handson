package com.ecommerce.domain;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

@Entity
@Table(name = "payments")
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class Payment {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @Column(nullable = false)
    private String orderId;

    @Enumerated(EnumType.STRING)
    private PaymentStatus status;

    @Embedded
    @AttributeOverrides({
        @AttributeOverride(name = "amount",   column = @Column(name = "pay_amount")),
        @AttributeOverride(name = "currency", column = @Column(name = "pay_currency"))
    })
    private Money amount;

    private String paymentType;   // card, wallet, gift_points, bank_transfer
    private String gatewayId;
    private String gatewayReference;
    private Instant paidAt;
}
