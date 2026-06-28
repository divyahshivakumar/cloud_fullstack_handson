package com.ecommerce.repository;

import com.ecommerce.domain.Catalog;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface CatalogRepository extends JpaRepository<Catalog, String> {
    List<Catalog> findAllByStoreId(String storeId);
}
