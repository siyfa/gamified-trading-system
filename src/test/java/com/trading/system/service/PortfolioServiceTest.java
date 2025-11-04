package com.trading.system.service;

import com.trading.system.domain.*;
import com.trading.system.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PortfolioServiceTest {
    @Mock
    private PortfolioRepository portfolioRepository;
    @Mock
    private AssetRepository assetRepository;
    @Mock
    private UserRepository userRepository;

    private PortfolioService portfolioService;

    @BeforeEach
    void setUp() {
        portfolioService = new PortfolioService(portfolioRepository, assetRepository, userRepository);
    }

    @Test
    void shouldCreatePortfolioForUser() {
        String userId = "user1";
        when(userRepository.existsById(userId)).thenReturn(true);
        when(portfolioRepository.findByUserId(userId)).thenReturn(Optional.empty());
        when(portfolioRepository.save(any(Portfolio.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Portfolio portfolio = portfolioService.createPortfolio(userId);

        assertNotNull(portfolio);
        assertEquals(userId, portfolio.getUserId());
        assertEquals(0.0, portfolio.getCashBalance());
        verify(portfolioRepository).save(portfolio);
    }

    @Test
    void shouldThrowExceptionWhenUserNotFound() {
        String userId = "user1";
        when(userRepository.existsById(userId)).thenReturn(false);

        assertThrows(IllegalArgumentException.class, () -> {
            portfolioService.createPortfolio(userId);
        });
    }

    @Test
    void shouldThrowExceptionWhenPortfolioAlreadyExists() {
        String userId = "user1";
        Portfolio existing = new Portfolio(userId);
        when(userRepository.existsById(userId)).thenReturn(true);
        when(portfolioRepository.findByUserId(userId)).thenReturn(Optional.of(existing));

        assertThrows(IllegalArgumentException.class, () -> {
            portfolioService.createPortfolio(userId);
        });
    }

    @Test
    void shouldFundPortfolio() {
        String userId = "user1";
        Portfolio portfolio = new Portfolio(userId, 100.0);
        when(portfolioRepository.findByUserId(userId)).thenReturn(Optional.of(portfolio));
        when(portfolioRepository.save(any(Portfolio.class))).thenAnswer(invocation -> invocation.getArgument(0));

        portfolioService.fundPortfolio(userId, 500.0);

        assertEquals(600.0, portfolio.getCashBalance(), 0.01);
        verify(portfolioRepository).save(portfolio);
    }

    @Test
    void shouldThrowExceptionWhenPortfolioNotFoundForFunding() {
        String userId = "user1";
        when(portfolioRepository.findByUserId(userId)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> {
            portfolioService.fundPortfolio(userId, 500.0);
        });
    }

    @Test
    void shouldCalculatePortfolioValue() {
        String userId = "user1";
        Portfolio portfolio = new Portfolio(userId, 1000.0);
        portfolio.addAsset("asset1", 10);
        portfolio.addAsset("asset2", 5);

        Asset asset1 = new Asset("asset1", "Asset 1", AssetType.STOCK, 100.0);
        Asset asset2 = new Asset("asset2", "Asset 2", AssetType.STOCK, 50.0);

        when(portfolioRepository.findByUserId(userId)).thenReturn(Optional.of(portfolio));
        when(assetRepository.findAllAsMap()).thenReturn(
                java.util.Map.of("asset1", asset1, "asset2", asset2)
        );

        double value = portfolioService.calculatePortfolioValue(userId);

        // 1000 (cash) + 10*100 (asset1) + 5*50 (asset2) = 1000 + 1000 + 250 = 2250
        assertEquals(2250.0, value, 0.01);
    }

    @Test
    void shouldReturnOptionalPortfolio() {
        String userId = "user1";
        Portfolio portfolio = new Portfolio(userId);
        when(portfolioRepository.findByUserId(userId)).thenReturn(Optional.of(portfolio));

        Optional<Portfolio> result = portfolioService.getPortfolio(userId);

        assertTrue(result.isPresent());
        assertEquals(portfolio, result.get());
    }
}

