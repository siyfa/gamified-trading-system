package com.trading.system.domain;

import java.time.Instant;
import java.util.Objects;

public class Order {
    private final String orderId;
    private final String userId;
    private final String assetId;
    private final OrderType type;
    private final int quantity;
    private final double price;
    private final double orderValue; // quantity * price
    private OrderStatus status;
    private final Instant timestamp;
    private Instant filledAt;

    public Order(String orderId, String userId, String assetId, OrderType type, 
                 int quantity, double price) {
        this.orderId = Objects.requireNonNull(orderId, "Order ID cannot be null");
        this.userId = Objects.requireNonNull(userId, "User ID cannot be null");
        this.assetId = Objects.requireNonNull(assetId, "Asset ID cannot be null");
        this.type = Objects.requireNonNull(type, "Order type cannot be null");
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be positive");
        }
        if (price < 0) {
            throw new IllegalArgumentException("Price cannot be negative");
        }
        this.quantity = quantity;
        this.price = price;
        this.orderValue = quantity * price;
        this.status = OrderStatus.PENDING;
        this.timestamp = Instant.now();
    }

    public String getOrderId() {
        return orderId;
    }

    public String getUserId() {
        return userId;
    }

    public String getAssetId() {
        return assetId;
    }

    public OrderType getType() {
        return type;
    }

    public int getQuantity() {
        return quantity;
    }

    public double getPrice() {
        return price;
    }

    public double getOrderValue() {
        return orderValue;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public Instant getTimestamp() {
        return timestamp;
    }

    public Instant getFilledAt() {
        return filledAt;
    }

    public void markAsFilled() {
        this.status = OrderStatus.FILLED;
        this.filledAt = Instant.now();
    }

    public void markAsRejected() {
        this.status = OrderStatus.REJECTED;
    }

    public void markAsCancelled() {
        if (this.status == OrderStatus.PENDING) {
            this.status = OrderStatus.CANCELLED;
        }
    }

    public boolean isPending() {
        return status == OrderStatus.PENDING;
    }
}


