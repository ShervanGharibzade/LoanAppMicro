package org.fl.walletservice.repository;

import org.fl.walletservice.domain.Wallet;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface WalletRepository extends JpaRepository<Wallet, UUID> {
    boolean existsByUserId(UUID id);
}
