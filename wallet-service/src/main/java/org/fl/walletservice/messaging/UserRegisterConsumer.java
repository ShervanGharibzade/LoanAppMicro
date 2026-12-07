package org.fl.walletservice.messaging;


import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.fl.walletservice.domain.ProcessedMessage;
import org.fl.walletservice.event.UserRegisteredEnvelope;
import org.fl.walletservice.dto.WalletResponse;
import org.fl.walletservice.repository.ProcessedMessageRepository;
import org.fl.walletservice.service.WalletService;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;


@Component
@Slf4j
@RequiredArgsConstructor
public class UserRegisterConsumer {

    private final ObjectMapper objectMapper = new ObjectMapper();
    private final WalletService walletService;
    private final ProcessedMessageRepository processedMessageRepository;

    @KafkaListener(topics = {"$kafka.topics.user-registered"})
    @Transactional
    public void consume(String message) throws Exception {
        UserRegisteredEnvelope event = objectMapper.readValue(message, UserRegisteredEnvelope.class);

        if (processedMessageRepository.existsById(event.eventId())){
            log.info("Processed message with id {} already exists", event.eventId());
            return;
        }

        WalletResponse Saved = walletService.create(event.eventId());

        log.info("Created new wallet {}", Saved);

        processedMessageRepository.save(
                ProcessedMessage.builder()
                        .eventId(event.eventId())
                        .eventType(event.eventType())
                        .build()
        );

    }
}
