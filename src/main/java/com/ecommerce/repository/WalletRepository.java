package com.ecommerce.repository;

import com.ecommerce.domain.Wallet;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface WalletRepository extends JpaRepository<Wallet, String> {
    Optional<Wallet> findByMemberId(String memberId);
}
