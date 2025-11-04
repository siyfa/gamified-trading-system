package com.trading.system.repository;

import com.trading.system.domain.Portfolio;
import org.springframework.stereotype.Repository;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class InMemoryPortfolioRepository implements PortfolioRepository {
    private final Map<String, Portfolio> portfolios = new ConcurrentHashMap<>();

    @Override
    public Portfolio save(Portfolio portfolio) {
        portfolios.put(portfolio.getUserId(), portfolio);
        return portfolio;
    }

    @Override
    public Optional<Portfolio> findByUserId(String userId) {
        return Optional.ofNullable(portfolios.get(userId));
    }

    @Override
    public void deleteByUserId(String userId) {
        portfolios.remove(userId);
    }
}


