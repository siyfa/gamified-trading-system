package com.trading.system.dto;

import com.trading.system.domain.User;

public record UserResponse(
    String userId,
    String username,
    int gemCount,
    int rank,
    int totalTrades
) {
    public static UserResponse from(User user) {
        return new UserResponse(
            user.getUserId(),
            user.getUsername(),
            user.getGemCount(),
            user.getRank(),
            user.getTotalTrades()
        );
    }
}


