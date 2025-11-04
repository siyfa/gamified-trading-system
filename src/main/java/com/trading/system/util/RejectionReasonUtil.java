package com.trading.system.util;

import com.trading.system.domain.Asset;
import com.trading.system.domain.Order;
import com.trading.system.domain.OrderType;

public class RejectionReasonUtil {
    private static final double PRICE_THRESHOLD = 0.05; // 5%

    public static String computeRejectionReason(Order order, Asset asset) {
        if (asset == null) {
            return "Asset not found";
        }

        double currentPrice = asset.currentPrice();
        double orderPrice = order.getPrice();
        double threshold = currentPrice * PRICE_THRESHOLD;

        if (order.getType() == OrderType.BUY && orderPrice < (currentPrice - threshold)) {
            return String.format("Order price %.2f is too far below current asset price %.2f. Price must be within 5%% of current price.",
                    orderPrice, currentPrice);
        }
        if (order.getType() == OrderType.SELL && orderPrice > (currentPrice + threshold)) {
            return String.format("Order price %.2f is too far above current asset price %.2f. Price must be within 5%% of current price.",
                    orderPrice, currentPrice);
        }
        return "Order rejected";
    }
}

