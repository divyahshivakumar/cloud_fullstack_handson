package com.ecommerce.domain;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "catalogs")
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class Catalog {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "store_id", nullable = false)
    private Store store;

    @Column(nullable = false)
    private String name;

    private String description;
    private String entitlementGroup;

    @Builder.Default
    @OneToMany(mappedBy = "catalog", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Product> products = new ArrayList<>();

    private Instant createdAt;

    @PrePersist
    void onCreate() { createdAt = Instant.now(); }
}
