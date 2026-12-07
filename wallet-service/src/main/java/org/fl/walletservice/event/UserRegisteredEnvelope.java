package org.fl.walletservice.event;

import java.time.Instant;
import java.util.UUID;

public record UserRegisteredEnvelope(
        UUID eventId,
        String eventType,
        int version,
        Instant occurredAt,
        UserRegisteredPayload payload
) {
}

