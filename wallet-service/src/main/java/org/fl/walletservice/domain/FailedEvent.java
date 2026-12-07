
package org.fl.walletservice.domain;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(
        name = "failed_events",
        indexes = {
                @Index(name = "idx_failed_event_id", columnList = "event_id"),
                @Index(name = "idx_failed_event_resolved", columnList = "resolved")
        }
)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FailedEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "event_id")
    private UUID eventId;

    private String topic;

    @Column(columnDefinition = "TEXT")
    private String payload;

    @Column(columnDefinition = "TEXT")
    private String errorMessage;

    private Instant failedAt;

    @Builder.Default
    private boolean resolved = false;

    @Builder.Default
    private int retryCount = 0;
}
