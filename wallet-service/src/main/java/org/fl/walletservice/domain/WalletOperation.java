package org.fl.walletservice.domain;

import jakarta.persistence.*;
import lombok.*;
import org.fl.walletservice.dto.OperationStatus;
import org.fl.walletservice.dto.OperationType;
import org.springframework.data.annotation.CreatedDate;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(
        name = "wallet_operations",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_wallet_operation_transaction_type",
                        columnNames = {"transaction_id", "operation_type"}
                )
        }
)
@AllArgsConstructor
@NoArgsConstructor
@Setter
@Getter
@Builder
public class WalletOperation {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "transaction_id", nullable = false)
    private UUID transactionId;

    @Column(name = "wallet_id", nullable = false)
    private UUID walletId;

    @Column(nullable = false, precision = 19, scale = 8)
    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    @Column(name = "operation_type", nullable = false)
    private OperationType operationType;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private OperationStatus status;

    @CreatedDate
    @Column(name = "created_at", nullable = false)
    private Instant createdAt;


    @PrePersist
    protected void onCreate() {
        if (createdAt == null) {
            createdAt = Instant.now();
        }
    }

}