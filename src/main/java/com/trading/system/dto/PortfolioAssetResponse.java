package com.trading.system.dto;

import com.trading.system.domain.PortfolioAsset;

public record PortfolioAssetResponse(
    String assetId,
    int quantity
) {
    public static PortfolioAssetResponse from(PortfolioAsset asset) {
        return new PortfolioAssetResponse(asset.assetId(), asset.quantity());
    }
}


