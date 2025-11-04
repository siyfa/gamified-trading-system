package com.trading.system.dto;

import com.trading.system.domain.Order;
import com.trading.system.domain.OrderStatus;
import com.trading.system.domain.OrderType;

import java.time.Instant;

public record OrderResponse(
    String orderId,
    String userId,
    String assetId,
    OrderType type,
    int quantity,
    double price,
    double orderValue,
    OrderStatus status,
    Instant timestamp,
    Instant filledAt,
    String rejectionReason
) {
    public static OrderResponse from(Order order) {
        return new OrderResponse(
            order.getOrderId(),
            order.getUserId(),
            order.getAssetId(),
            order.getType(),
            order.getQuantity(),
            order.getPrice(),
            order.getOrderValue(),
            order.getStatus(),
            order.getTimestamp(),
            order.getFilledAt(),
            null // No rejection reason in Order domain
        );
    }

    public static OrderResponse from(Order order, String rejectionReason) {
        return new OrderResponse(
            order.getOrderId(),
            order.getUserId(),
            order.getAssetId(),
            order.getType(),
            order.getQuantity(),
            order.getPrice(),
            order.getOrderValue(),
            order.getStatus(),
            order.getTimestamp(),
            order.getFilledAt(),
            rejectionReason
        );
    }
}

