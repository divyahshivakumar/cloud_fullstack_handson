package com.ecommerce.repository;

import com.ecommerce.domain.StorePolicy;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface StorePolicyRepository extends JpaRepository<StorePolicy, String> {
    Optional<StorePolicy> findByStoreId(String storeId);
}
