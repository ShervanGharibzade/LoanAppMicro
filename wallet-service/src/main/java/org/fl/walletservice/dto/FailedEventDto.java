package org.fl.walletservice.dto;

import org.fl.walletservice.event.UserRegisteredPayload;

public record FailedEventDto(
        UserRegisteredPayload event,
        String errorMessage,
        String topic,
        String payload
){
}
