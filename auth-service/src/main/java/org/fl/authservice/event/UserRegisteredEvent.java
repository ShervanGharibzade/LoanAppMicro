package org.fl.authservice.event;

import java.util.UUID;

public record UserRegisteredEvent(
        UUID userId,
        String email
) {}