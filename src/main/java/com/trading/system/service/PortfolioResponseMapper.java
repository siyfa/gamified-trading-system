package com.trading.system.service;

import com.trading.system.domain.Portfolio;
import com.trading.system.dto.PortfolioAssetResponse;
import com.trading.system.dto.PortfolioResponse;

import java.util.List;
import java.util.stream.Collectors;

public class PortfolioResponseMapper {
    
    public static PortfolioResponse toResponse(String userId, Portfolio portfolio, double totalValue) {
        List<PortfolioAssetResponse> assets = portfolio.getAssets().stream()
                .map(PortfolioAssetResponse::from)
                .collect(Collectors.toList());
        
        return new PortfolioResponse(userId, assets, portfolio.getCashBalance(), totalValue);
    }
}

