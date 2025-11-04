package com.trading.system.dto;

import java.util.List;

public record PortfolioResponse(
    String userId,
    List<PortfolioAssetResponse> assets,
    double cashBalance,
    double totalValue
) {}


