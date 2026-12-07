package org.fl.walletservice.service;

import lombok.RequiredArgsConstructor;
import org.fl.walletservice.domain.Wallet;
import org.fl.walletservice.dto.WalletResponse;
import org.fl.walletservice.exception.UserAlreadyHaveWalletException;
import org.fl.walletservice.repository.WalletRepository;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class WalletService {

    private final WalletRepository walletRepository;


    public WalletResponse create(UUID id){
        boolean walletExists = walletRepository.existsByUserId(id);

        if(walletExists){
            throw new UserAlreadyHaveWalletException();
        }

        Wallet wallet = Wallet.builder()
                .userId(id)
                .build();

        walletRepository.save(wallet);

        return new  WalletResponse(
                wallet.getId(),
                wallet.getCurrency(),
                wallet.getAvailableBalance(),
                wallet.getReservedBalance()
        );
    }
}
