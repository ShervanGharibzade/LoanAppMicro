package org.fl.walletservice.repository;

import org.fl.walletservice.domain.WalletOperation;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WalletOperationRepository extends JpaRepository<WalletOperation, Long> {}
