package com.trading.system.domain;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class PortfolioTest {
    private Portfolio portfolio;
    private Map<String, Asset> assetRegistry;

    @BeforeEach
    void setUp() {
        portfolio = new Portfolio("user1");
        assetRegistry = new HashMap<>();
        assetRegistry.put("AAPL", new Asset("AAPL", "Apple Inc.", AssetType.STOCK, 175.50));
        assetRegistry.put("GOOGL", new Asset("GOOGL", "Alphabet Inc.", AssetType.STOCK, 140.25));
    }

    @Test
    void shouldAddAssetToPortfolio() {
        portfolio.addAsset("AAPL", 10);
        
        var asset = portfolio.getAsset("AAPL");
        assertTrue(asset.isPresent());
        assertEquals(10, asset.get().quantity());
    }

    @Test
    void shouldUpdateQuantityWhenAddingExistingAsset() {
        portfolio.addAsset("AAPL", 10);
        portfolio.addAsset("AAPL", 5);
        
        var asset = portfolio.getAsset("AAPL");
        assertTrue(asset.isPresent());
        assertEquals(15, asset.get().quantity());
    }

    @Test
    void shouldRemoveAssetFromPortfolio() {
        portfolio.addAsset("AAPL", 10);
        portfolio.removeAsset("AAPL", 5);
        
        var asset = portfolio.getAsset("AAPL");
        assertTrue(asset.isPresent());
        assertEquals(5, asset.get().quantity());
    }

    @Test
    void shouldRemoveAssetCompletelyWhenQuantityIsZero() {
        portfolio.addAsset("AAPL", 10);
        portfolio.removeAsset("AAPL", 10);
        
        var asset = portfolio.getAsset("AAPL");
        assertTrue(asset.isEmpty());
    }

    @Test
    void shouldThrowExceptionWhenRemovingMoreThanAvailable() {
        portfolio.addAsset("AAPL", 10);
        
        assertThrows(IllegalArgumentException.class, () -> {
            portfolio.removeAsset("AAPL", 15);
        });
    }

    @Test
    void shouldCalculatePortfolioValue() {
        portfolio.addAsset("AAPL", 10);
        portfolio.addAsset("GOOGL", 5);
        
        double value = portfolio.calculateValue(assetRegistry);
        assertEquals(10 * 175.50 + 5 * 140.25, value, 0.01);
    }

    @Test
    void shouldReturnFalseWhenAssetNotAvailable() {
        assertFalse(portfolio.hasAsset("AAPL", 10));
        
        portfolio.addAsset("AAPL", 5);
        assertFalse(portfolio.hasAsset("AAPL", 10));
        assertTrue(portfolio.hasAsset("AAPL", 5));
    }

    @Test
    void shouldInitializeWithZeroCashBalance() {
        Portfolio newPortfolio = new Portfolio("user1");
        assertEquals(0.0, newPortfolio.getCashBalance());
    }

    @Test
    void shouldInitializeWithInitialCashBalance() {
        Portfolio newPortfolio = new Portfolio("user1", 1000.0);
        assertEquals(1000.0, newPortfolio.getCashBalance());
    }

    @Test
    void shouldAddCashToPortfolio() {
        portfolio.addCash(500.0);
        assertEquals(500.0, portfolio.getCashBalance());
    }

    @Test
    void shouldDeductCashFromPortfolio() {
        Portfolio portfolioWithCash = new Portfolio("user1", 1000.0);
        portfolioWithCash.deductCash(300.0);
        assertEquals(700.0, portfolioWithCash.getCashBalance());
    }

    @Test
    void shouldThrowExceptionWhenDeductingMoreCashThanAvailable() {
        Portfolio portfolioWithCash = new Portfolio("user1", 100.0);
        
        assertThrows(IllegalArgumentException.class, () -> {
            portfolioWithCash.deductCash(200.0);
        });
    }

    @Test
    void shouldCheckSufficientCash() {
        Portfolio portfolioWithCash = new Portfolio("user1", 1000.0);
        assertTrue(portfolioWithCash.hasSufficientCash(500.0));
        assertFalse(portfolioWithCash.hasSufficientCash(1500.0));
    }

    @Test
    void shouldIncludeCashInPortfolioValue() {
        Portfolio portfolioWithCash = new Portfolio("user1", 1000.0);
        portfolioWithCash.addAsset("AAPL", 10);
        
        double value = portfolioWithCash.calculateValue(assetRegistry);
        // 1000 (cash) + 10 * 175.50 (assets) = 1000 + 1755 = 2755
        assertEquals(2755.0, value, 0.01);
    }
}


