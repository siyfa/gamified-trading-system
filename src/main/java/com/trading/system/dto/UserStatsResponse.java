package com.trading.system.dto;

import com.trading.system.domain.User;

public record UserStatsResponse(
    String userId,
    String username,
    int gemCount,
    int rank,
    int totalTrades,
    int consecutiveTrades,
    double portfolioValue
) {
    public static UserStatsResponse from(User user, double portfolioValue) {
        return new UserStatsResponse(
            user.getUserId(),
            user.getUsername(),
            user.getGemCount(),
            user.getRank(),
            user.getTotalTrades(),
            user.getConsecutiveTrades(),
            portfolioValue
        );
    }
}


