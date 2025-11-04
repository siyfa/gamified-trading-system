package com.trading.system.domain;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class Portfolio {
    private final String userId;
    private final Map<String, PortfolioAsset> assets; // assetId -> PortfolioAsset
    private double cashBalance; // Cash available for trading

    public Portfolio(String userId) {
        this.userId = Objects.requireNonNull(userId, "User ID cannot be null");
        this.assets = new ConcurrentHashMap<>();
        this.cashBalance = 0.0;
    }

    public Portfolio(String userId, double initialCashBalance) {
        this.userId = Objects.requireNonNull(userId, "User ID cannot be null");
        this.assets = new ConcurrentHashMap<>();
        this.cashBalance = initialCashBalance;
    }

    public String getUserId() {
        return userId;
    }

    public List<PortfolioAsset> getAssets() {
        return new ArrayList<>(assets.values());
    }

    public Optional<PortfolioAsset> getAsset(String assetId) {
        return Optional.ofNullable(assets.get(assetId));
    }

    public void addAsset(String assetId, int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be positive");
        }
        assets.compute(assetId, (id, existing) -> 
            existing == null 
                ? new PortfolioAsset(assetId, quantity)
                : existing.withQuantity(existing.quantity() + quantity)
        );
    }

    public void removeAsset(String assetId, int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be positive");
        }
        PortfolioAsset existing = assets.get(assetId);
        if (existing == null || existing.quantity() < quantity) {
            throw new IllegalArgumentException(
                "Insufficient quantity. Available: " + 
                (existing != null ? existing.quantity() : 0) + 
                ", Requested: " + quantity
            );
        }
        int newQuantity = existing.quantity() - quantity;
        if (newQuantity == 0) {
            assets.remove(assetId);
        } else {
            assets.put(assetId, existing.withQuantity(newQuantity));
        }
    }

    public void removeAsset(String assetId) {
        assets.remove(assetId);
    }

    public boolean hasAsset(String assetId, int minQuantity) {
        return assets.containsKey(assetId) && 
               assets.get(assetId).quantity() >= minQuantity;
    }

    public double getCashBalance() {
        return cashBalance;
    }

    public void addCash(double amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Amount must be positive");
        }
        this.cashBalance += amount;
    }

    public void deductCash(double amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Amount must be positive");
        }
        if (this.cashBalance < amount) {
            throw new IllegalArgumentException(
                "Insufficient cash. Available: " + cashBalance + ", Required: " + amount
            );
        }
        this.cashBalance -= amount;
    }

    public boolean hasSufficientCash(double amount) {
        return cashBalance >= amount;
    }

    public double calculateValue(Map<String, Asset> assetRegistry) {
        double assetValue = assets.values().stream()
            .filter(pa -> assetRegistry.containsKey(pa.assetId()))
            .mapToDouble(pa -> {
                Asset asset = assetRegistry.get(pa.assetId());
                return pa.quantity() * asset.currentPrice();
            })
            .sum();
        return assetValue + cashBalance; // Total portfolio value = assets + cash
    }
}


