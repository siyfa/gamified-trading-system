package com.trading.system.repository;

import com.trading.system.domain.Portfolio;
import java.util.Optional;

public interface PortfolioRepository {
    Portfolio save(Portfolio portfolio);
    Optional<Portfolio> findByUserId(String userId);
    void deleteByUserId(String userId);
}


