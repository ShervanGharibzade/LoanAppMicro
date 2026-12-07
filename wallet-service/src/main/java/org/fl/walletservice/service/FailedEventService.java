package org.fl.walletservice.service;

import lombok.RequiredArgsConstructor;
import org.fl.walletservice.domain.FailedEvent;
import org.fl.walletservice.event.UserRegisteredEnvelope;
import org.fl.walletservice.repository.FailedEventRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

import java.time.Instant;


@Service
@RequiredArgsConstructor
public class FailedEventService {

    private final FailedEventRepository repository;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Transactional
    public void saveFailedEvent(
            UserRegisteredEnvelope event,
            String errorMessage,
            String topic
    ) {

        String payload;

        payload = objectMapper.writeValueAsString(event);

        FailedEvent failedEvent = FailedEvent.builder()
                .eventId(event.eventId())
                .topic(topic)
                .payload(payload)
                .errorMessage(errorMessage)
                .failedAt(Instant.now())
                .resolved(false)
                .retryCount(0)
                .build();

        repository.save(failedEvent);
    }
}
