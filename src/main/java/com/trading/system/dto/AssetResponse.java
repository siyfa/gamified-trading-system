package com.trading.system.dto;

import com.trading.system.domain.Asset;
import com.trading.system.domain.AssetType;

public record AssetResponse(
    String assetId,
    String name,
    AssetType type,
    double currentPrice
) {
    public static AssetResponse from(Asset asset) {
        return new AssetResponse(
            asset.assetId(),
            asset.name(),
            asset.type(),
            asset.currentPrice()
        );
    }
}


