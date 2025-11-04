package com.trading.system.service;

import com.trading.system.domain.Asset;
import com.trading.system.domain.Portfolio;
import com.trading.system.domain.PortfolioAsset;
import com.trading.system.repository.AssetRepository;
import com.trading.system.repository.PortfolioRepository;
import com.trading.system.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class PortfolioService {
    private static final Logger log = LoggerFactory.getLogger(PortfolioService.class);
    
    private final PortfolioRepository portfolioRepository;
    private final AssetRepository assetRepository;
    private final UserRepository userRepository;

    public PortfolioService(
            PortfolioRepository portfolioRepository,
            AssetRepository assetRepository,
            UserRepository userRepository) {
        this.portfolioRepository = portfolioRepository;
        this.assetRepository = assetRepository;
        this.userRepository = userRepository;
    }

    public Portfolio createPortfolio(String userId) {
        // Validate user exists first
        if (!userRepository.existsById(userId)) {
            throw new IllegalArgumentException("User not found: " + userId);
        }
        
        // Check if portfolio already exists
        if (portfolioRepository.findByUserId(userId).isPresent()) {
            throw new IllegalArgumentException("Portfolio already exists for user: " + userId);
        }
        
        Portfolio portfolio = new Portfolio(userId); // Starts with 0 cash balance
        portfolioRepository.save(portfolio);
        
        log.info("Created portfolio for user: {}", userId);
        return portfolio;
    }

    public void fundPortfolio(String userId, double amount) {
        Portfolio portfolio = portfolioRepository.findByUserId(userId)
                .orElseThrow(() -> new IllegalArgumentException("Portfolio not found for user: " + userId));
        
        portfolio.addCash(amount);
        portfolioRepository.save(portfolio);
        
        log.info("Funded portfolio with {} for user {}", amount, userId);
    }

    public Optional<Portfolio> getPortfolio(String userId) {
        return portfolioRepository.findByUserId(userId);
    }

    public void addAssetToPortfolio(String userId, String assetId, int quantity) {
        Portfolio portfolio = portfolioRepository.findByUserId(userId)
                .orElseThrow(() -> new IllegalArgumentException("Portfolio not found for user: " + userId));
        
        assetRepository.findById(assetId)
                .orElseThrow(() -> new IllegalArgumentException("Asset not found: " + assetId));
        
        portfolio.addAsset(assetId, quantity);
        portfolioRepository.save(portfolio);
        
        log.info("Added {} units of asset {} to portfolio of user {}", quantity, assetId, userId);
    }

    public void removeAssetFromPortfolio(String userId, String assetId, int quantity) {
        Portfolio portfolio = portfolioRepository.findByUserId(userId)
                .orElseThrow(() -> new IllegalArgumentException("Portfolio not found for user: " + userId));
        
        portfolio.removeAsset(assetId, quantity);
        portfolioRepository.save(portfolio);
        
        log.info("Removed {} units of asset {} from portfolio of user {}", quantity, assetId, userId);
    }

    public void removeAssetFromPortfolio(String userId, String assetId) {
        Portfolio portfolio = portfolioRepository.findByUserId(userId)
                .orElseThrow(() -> new IllegalArgumentException("Portfolio not found for user: " + userId));
        
        portfolio.removeAsset(assetId);
        portfolioRepository.save(portfolio);
        
        log.info("Removed asset {} from portfolio of user {}", assetId, userId);
    }

    public double calculatePortfolioValue(String userId) {
        Portfolio portfolio = portfolioRepository.findByUserId(userId)
                .orElseThrow(() -> new IllegalArgumentException("Portfolio not found for user: " + userId));
        
        Map<String, Asset> assetRegistry = assetRepository.findAllAsMap();
        return portfolio.calculateValue(assetRegistry); // Now includes cash balance
    }

    public List<PortfolioAsset> getPortfolioAssets(String userId) {
        Portfolio portfolio = portfolioRepository.findByUserId(userId)
                .orElseThrow(() -> new IllegalArgumentException("Portfolio not found for user: " + userId));
        
        return portfolio.getAssets();
    }
}


