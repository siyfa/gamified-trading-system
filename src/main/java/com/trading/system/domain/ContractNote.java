package com.trading.system.domain;

import java.time.Instant;
import java.util.Objects;

public record ContractNote(
    String contractNoteId,
    String orderId,
    String userId,
    String assetId,
    OrderType type,
    int fillQuantity,
    double fillPrice,
    double fees,
    Instant executedAt
) {
    public ContractNote {
        Objects.requireNonNull(contractNoteId, "Contract note ID cannot be null");
        Objects.requireNonNull(orderId, "Order ID cannot be null");
        Objects.requireNonNull(userId, "User ID cannot be null");
        Objects.requireNonNull(assetId, "Asset ID cannot be null");
        Objects.requireNonNull(type, "Order type cannot be null");
        Objects.requireNonNull(executedAt, "Execution time cannot be null");
        if (fillQuantity <= 0) {
            throw new IllegalArgumentException("Fill quantity must be positive");
        }
        if (fillPrice < 0) {
            throw new IllegalArgumentException("Fill price cannot be negative");
        }
        if (fees < 0) {
            throw new IllegalArgumentException("Fees cannot be negative");
        }
    }
}


