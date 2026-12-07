
package org.fl.walletservice.consumer;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.fl.walletservice.event.UserRegisteredEnvelope;
import org.fl.walletservice.service.FailedEventService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

@Component
@Slf4j
@RequiredArgsConstructor
public class FailedEventConsumer {

    @Value("${kafka.topics.user-registered.DLT}")
    private String userRegisteredDlt;
    private final ObjectMapper objectMapper = new ObjectMapper();

    private final FailedEventService failedEventService;

    @KafkaListener(
            topics = "${kafka.topics.user-registered.DLT}",
            groupId = "wallet-dlt-handler"
    )
    public void handle(
            String message,
            @Header(
                    name = KafkaHeaders.DLT_EXCEPTION_MESSAGE,
                    required = false
            )
            String errorMessage
    ) throws Exception {

        UserRegisteredEnvelope event =
                objectMapper.readValue(
                        message,
                        UserRegisteredEnvelope.class
                );

        failedEventService.saveFailedEvent(
                event,
                errorMessage,
                userRegisteredDlt
        );
    }
}
