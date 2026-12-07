package org.fl.walletservice.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record WalletResponse(
        UUID id,
        String currency,
        BigDecimal availableBalance,
        BigDecimal reservedBalance
) {
}