package com.trading.system.domain;

import java.util.Objects;

public record Asset(
    String assetId,
    String name,
    AssetType type,
    double currentPrice
) {
    public Asset {
        Objects.requireNonNull(assetId, "Asset ID cannot be null");
        Objects.requireNonNull(name, "Asset name cannot be null");
        Objects.requireNonNull(type, "Asset type cannot be null");
        if (assetId.isBlank()) {
            throw new IllegalArgumentException("Asset ID cannot be blank");
        }
        if (name.isBlank()) {
            throw new IllegalArgumentException("Asset name cannot be blank");
        }
        if (currentPrice < 0) {
            throw new IllegalArgumentException("Asset price cannot be negative");
        }
    }
}


