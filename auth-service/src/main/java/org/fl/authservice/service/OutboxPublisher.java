package org.fl.authservice.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.fl.authservice.domain.OutboxEvent;
import org.fl.authservice.repository.OutboxRepository;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.concurrent.TimeUnit;

@Component
@Slf4j
@RequiredArgsConstructor
@ConditionalOnProperty(name = "loanapp.outbox.publisher.enabled", havingValue = "true", matchIfMissing = true)
public class OutboxPublisher {

    private final OutboxRepository repository;
    private final KafkaTemplate<String, String> kafka;

    @Scheduled(fixedRate = 1000)
    @Transactional
    public void publish() {
        for (OutboxEvent e : repository.findTop50ByPublishedAtIsNullOrderByCreatedAtAsc()) {
            try {
                var result = kafka.send(
                        e.getTopic(),
                        e.getMessageKey(),
                        e.getPayload()
                ).get(5, TimeUnit.SECONDS);

                var metadata = result.getRecordMetadata();

                kafka.send(e.getTopic(), e.getMessageKey(), e.getPayload()).get(5, TimeUnit.SECONDS);

                log.info(
                        "Event published: id={}, topic={}, partition={}, offset={}",
                        e.getId(),
                        metadata.topic(),
                        metadata.partition(),
                        metadata.offset()
                );


                e.markAsPublished();
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
                return;
            } catch (Exception ex) {
                log.warn("Outbox publish failed for {}, will retry: {}", e.getId(), ex.getMessage());
                return; // ترتیب حفظ شود؛ تیک بعدی دوباره تلاش می‌کند
            }
        }
    }
}
