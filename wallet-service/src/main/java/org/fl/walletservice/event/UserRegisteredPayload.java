package org.fl.walletservice.event;

import java.util.UUID;

public record UserRegisteredPayload(
        UUID userId,
        String email
) {
}