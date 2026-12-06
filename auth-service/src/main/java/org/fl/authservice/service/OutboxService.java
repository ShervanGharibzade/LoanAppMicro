package org.fl.authservice.service;

import lombok.RequiredArgsConstructor;
import org.fl.authservice.domain.OutboxEvent;
import org.fl.authservice.repository.OutboxRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.core.JsonProcessingException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class OutboxService {
    private final OutboxRepository repository;
    private final ObjectMapper mapper = new ObjectMapper();

    @Transactional(propagation = Propagation.MANDATORY)
    public void add(String topic, String key, String type, Object event) {
        try {
            OutboxEvent message = OutboxEvent.builder()
                    .id(UUID.randomUUID())
                    .topic(topic)
                    .messageKey(key)
                    .eventType(type)
                    .payload(mapper.writeValueAsString(event))
                    .createdAt(LocalDateTime.now())
                    .build();

            repository.save(message);

        } catch (JsonProcessingException e) {
            throw new IllegalStateException(
                    "Cannot serialize event " + type, e
            );
        }
    }
}

