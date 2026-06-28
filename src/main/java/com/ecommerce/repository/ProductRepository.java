package com.ecommerce.repository;

import com.ecommerce.domain.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ProductRepository extends JpaRepository<Product, String> {

    @Query("""
        SELECT p FROM Product p WHERE p.catalog.id = :catalogId
          AND (:category IS NULL OR p.category = :category)
          AND (:brand    IS NULL OR p.brand    = :brand)
          AND (:onSale   IS NULL OR p.onSale   = :onSale)
    """)
    List<Product> search(
            @Param("catalogId") String catalogId,
            @Param("category")  String category,
            @Param("brand")     String brand,
            @Param("onSale")    Boolean onSale);
}
