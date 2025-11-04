package com.trading.system.dto;

import com.trading.system.domain.ContractNote;
import com.trading.system.domain.OrderType;

import java.time.Instant;

public record ContractNoteResponse(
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
    public static ContractNoteResponse from(ContractNote contractNote) {
        return new ContractNoteResponse(
            contractNote.contractNoteId(),
            contractNote.orderId(),
            contractNote.userId(),
            contractNote.assetId(),
            contractNote.type(),
            contractNote.fillQuantity(),
            contractNote.fillPrice(),
            contractNote.fees(),
            contractNote.executedAt()
        );
    }
}


