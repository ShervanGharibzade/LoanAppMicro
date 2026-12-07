package org.fl.walletservice.service;

import lombok.RequiredArgsConstructor;
import org.fl.walletservice.repository.WalletOperationRepository;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class WalletOperationService {

    private final WalletOperationRepository walletOperationRepository;
}
