package com.trading.system.service;

import com.trading.system.domain.Asset;
import com.trading.system.repository.AssetRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Random;

/**
 * Service for managing dynamic asset prices.
 * Simulates price changes to make trading more realistic.
 */
@Service
public class AssetPriceService {
    private static final Logger log = LoggerFactory.getLogger(AssetPriceService.class);
    private static final double PRICE_VOLATILITY = 0.02; // 2% max change per update
    private final Random random = new Random();
    
    private final AssetRepository assetRepository;

    public AssetPriceService(AssetRepository assetRepository) {
        this.assetRepository = assetRepository;
    }

    /**
     * Updates the price of a specific asset.
     */
    public void updateAssetPrice(String assetId, double newPrice) {
        Asset asset = assetRepository.findById(assetId)
                .orElseThrow(() -> new IllegalArgumentException("Asset not found: " + assetId));
        
        if (newPrice < 0) {
            throw new IllegalArgumentException("Price cannot be negative");
        }
        
        Asset updatedAsset = new Asset(
            asset.assetId(),
            asset.name(),
            asset.type(),
            newPrice
        );
        
        assetRepository.save(updatedAsset);
        log.info("Updated price for asset {} from {} to {}", assetId, asset.currentPrice(), newPrice);
    }

    /**
     * Simulates price changes for all assets (bonus feature).
     * Runs periodically to simulate market fluctuations.
     */
    @Scheduled(fixedDelay = 30000) // Every 30 seconds
    public void simulatePriceChanges() {
        List<Asset> assets = assetRepository.findAll();
        
        for (Asset asset : assets) {
            double currentPrice = asset.currentPrice();
            double changePercent = (random.nextDouble() * 2 - 1) * PRICE_VOLATILITY; // -2% to +2%
            double newPrice = Math.max(0.01, currentPrice * (1 + changePercent)); // Ensure positive
            
            Asset updatedAsset = new Asset(
                asset.assetId(),
                asset.name(),
                asset.type(),
                newPrice
            );
            
            assetRepository.save(updatedAsset);
            log.debug("Simulated price change for {}: {} -> {} ({:.2f}%)", 
                     asset.assetId(), currentPrice, newPrice, changePercent * 100);
        }
        
        log.debug("Simulated price changes for {} assets", assets.size());
    }
}


