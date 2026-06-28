package com.ecommerce.domain;

import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "products")
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "catalog_id", nullable = false)
    private Catalog catalog;

    @Column(nullable = false)
    private String name;

    private String description;
    private String brand;
    private String category;

    @Embedded
    @AttributeOverrides({
        @AttributeOverride(name = "amount", column = @Column(name = "price_amount")),
        @AttributeOverride(name = "currency", column = @Column(name = "price_currency"))
    })
    private Money price;

    @Embedded
    @AttributeOverrides({
        @AttributeOverride(name = "amount", column = @Column(name = "sale_price_amount")),
        @AttributeOverride(name = "currency", column = @Column(name = "sale_price_currency"))
    })
    private Money salePrice;

    private Boolean onSale;
    private Integer stockQuantity;

    @Builder.Default
    @ElementCollection
    @CollectionTable(name = "product_cross_sells", joinColumns = @JoinColumn(name = "product_id"))
    @Column(name = "cross_sell_product_id")
    private List<String> crossSellProductIds = new ArrayList<>();

    @Builder.Default
    @ElementCollection
    @CollectionTable(name = "product_up_sells", joinColumns = @JoinColumn(name = "product_id"))
    @Column(name = "up_sell_product_id")
    private List<String> upSellProductIds = new ArrayList<>();

    @Builder.Default
    @ElementCollection
    @CollectionTable(name = "product_images", joinColumns = @JoinColumn(name = "product_id"))
    @Column(name = "image_url")
    private List<String> imageUrls = new ArrayList<>();
}
