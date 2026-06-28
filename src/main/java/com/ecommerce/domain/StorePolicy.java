package com.ecommerce.domain;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "store_policies")
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class StorePolicy {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @OneToOne
    @JoinColumn(name = "store_id")
    private Store store;

    private Integer returnWindowDays;
    private Boolean allowGuestCheckout;
    private Boolean taxIncluded;
    private String shippingPolicy;
}
