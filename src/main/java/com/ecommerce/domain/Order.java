package com.ecommerce.domain;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "orders")
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @Column(nullable = false)
    private String memberId;

    @Enumerated(EnumType.STRING)
    private OrderStatus status;

    @Builder.Default
    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<OrderItem> items = new ArrayList<>();

    @Embedded
    @AttributeOverrides({
        @AttributeOverride(name = "line1",       column = @Column(name = "ship_line1")),
        @AttributeOverride(name = "line2",       column = @Column(name = "ship_line2")),
        @AttributeOverride(name = "city",        column = @Column(name = "ship_city")),
        @AttributeOverride(name = "state",       column = @Column(name = "ship_state")),
        @AttributeOverride(name = "postalCode",  column = @Column(name = "ship_postal_code")),
        @AttributeOverride(name = "country",     column = @Column(name = "ship_country"))
    })
    private Address shippingAddress;

    @Embedded
    @AttributeOverrides({
        @AttributeOverride(name = "line1",       column = @Column(name = "bill_line1")),
        @AttributeOverride(name = "line2",       column = @Column(name = "bill_line2")),
        @AttributeOverride(name = "city",        column = @Column(name = "bill_city")),
        @AttributeOverride(name = "state",       column = @Column(name = "bill_state")),
        @AttributeOverride(name = "postalCode",  column = @Column(name = "bill_postal_code")),
        @AttributeOverride(name = "country",     column = @Column(name = "bill_country"))
    })
    private Address billingAddress;

    @Embedded
    @AttributeOverrides({
        @AttributeOverride(name = "amount",   column = @Column(name = "subtotal_amount")),
        @AttributeOverride(name = "currency", column = @Column(name = "subtotal_currency"))
    })
    private Money subtotal;

    @Embedded
    @AttributeOverrides({
        @AttributeOverride(name = "amount",   column = @Column(name = "discount_amount")),
        @AttributeOverride(name = "currency", column = @Column(name = "discount_currency"))
    })
    private Money discount;

    @Embedded
    @AttributeOverrides({
        @AttributeOverride(name = "amount",   column = @Column(name = "shipping_cost_amount")),
        @AttributeOverride(name = "currency", column = @Column(name = "shipping_cost_currency"))
    })
    private Money shippingCost;

    @Embedded
    @AttributeOverrides({
        @AttributeOverride(name = "amount",   column = @Column(name = "total_amount")),
        @AttributeOverride(name = "currency", column = @Column(name = "total_currency"))
    })
    private Money total;

    private String paymentId;
    private String shipmentId;
    private String notes;
    private String cancelReason;

    private Instant createdAt;
    private Instant updatedAt;

    @PrePersist
    void onCreate() { createdAt = updatedAt = Instant.now(); }

    @PreUpdate
    void onUpdate() { updatedAt = Instant.now(); }
}
