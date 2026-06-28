package com.ecommerce.domain;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "stores")
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class Store {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @Column(nullable = false)
    private String name;

    private String description;

    @Column(nullable = false)
    private String currency;

    @Builder.Default
    @OneToMany(mappedBy = "store", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Catalog> catalogs = new ArrayList<>();

    @OneToOne(mappedBy = "store", cascade = CascadeType.ALL)
    private StorePolicy policy;

    private Instant createdAt;

    @PrePersist
    void onCreate() {
        if (currency == null) currency = "USD";
        createdAt = Instant.now();
    }
}
