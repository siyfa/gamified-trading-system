package com.trading.system.domain;

import java.util.Objects;

public record PortfolioAsset(
    String assetId,
    int quantity
) {
    public PortfolioAsset {
        Objects.requireNonNull(assetId, "Asset ID cannot be null");
        if (assetId.isBlank()) {
            throw new IllegalArgumentException("Asset ID cannot be blank");
        }
        if (quantity < 0) {
            throw new IllegalArgumentException("Quantity cannot be negative");
        }
    }

    public PortfolioAsset withQuantity(int newQuantity) {
        return new PortfolioAsset(assetId, newQuantity);
    }
}


