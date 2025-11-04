package com.trading.system.domain;

import java.util.Objects;

public class User {
    private final String userId;
    private final String username;
    private int gemCount;
    private int rank;
    private int totalTrades;
    private int consecutiveTrades; // for streak bonus

    public User(String userId, String username) {
        this.userId = Objects.requireNonNull(userId, "User ID cannot be null");
        this.username = Objects.requireNonNull(username, "Username cannot be null");
        if (username.isBlank()) {
            throw new IllegalArgumentException("Username cannot be blank");
        }
        this.gemCount = 0;
        this.rank = 0;
        this.totalTrades = 0;
        this.consecutiveTrades = 0;
    }

    public String getUserId() {
        return userId;
    }

    public String getUsername() {
        return username;
    }

    public int getGemCount() {
        return gemCount;
    }

    public void addGems(int gems) {
        if (gems < 0) {
            throw new IllegalArgumentException("Cannot add negative gems");
        }
        this.gemCount += gems;
    }

    public int getRank() {
        return rank;
    }

    public void setRank(int rank) {
        if (rank < 0) {
            throw new IllegalArgumentException("Rank cannot be negative");
        }
        this.rank = rank;
    }

    public int getTotalTrades() {
        return totalTrades;
    }

    public void incrementTotalTrades() {
        this.totalTrades++;
    }

    public int getConsecutiveTrades() {
        return consecutiveTrades;
    }

    public void incrementConsecutiveTrades() {
        this.consecutiveTrades++;
    }

    public void resetConsecutiveTrades() {
        this.consecutiveTrades = 0;
    }
}


