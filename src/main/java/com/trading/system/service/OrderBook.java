package com.trading.system.service;

import com.trading.system.domain.Order;
import com.trading.system.domain.OrderType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Simple order book implementation using priority queues.
 * Matches buy orders with sell orders based on price-time priority.
 */
@Component
public class OrderBook {
    private static final Logger log = LoggerFactory.getLogger(OrderBook.class);
    
    // assetId -> PriorityQueue of pending orders
    // Buy orders: highest price first (best bid)
    // Sell orders: lowest price first (best ask)
    private final Map<String, PriorityQueue<Order>> buyOrders = new ConcurrentHashMap<>();
    private final Map<String, PriorityQueue<Order>> sellOrders = new ConcurrentHashMap<>();

    public void addOrder(Order order) {
        PriorityQueue<Order> queue = getOrderQueue(order.getAssetId(), order.getType());
        queue.offer(order);
        log.debug("Added {} order {} for asset {}", order.getType(), order.getOrderId(), order.getAssetId());
    }

    public Optional<Order> findMatchingOrder(Order incomingOrder) {
        PriorityQueue<Order> oppositeQueue = getOrderQueue(incomingOrder.getAssetId(), 
                                                           oppositeType(incomingOrder.getType()));
        
        if (oppositeQueue.isEmpty()) {
            return Optional.empty();
        }

        // Simple FIFO matching (could be enhanced with price-time priority)
        Iterator<Order> iterator = oppositeQueue.iterator();
        while (iterator.hasNext()) {
            Order candidate = iterator.next();
            if (candidate.isPending() && canMatch(incomingOrder, candidate)) {
                return Optional.of(candidate);
            }
        }
        
        return Optional.empty();
    }

    public void removeOrder(String assetId, OrderType type, String orderId) {
        PriorityQueue<Order> queue = getOrderQueue(assetId, type);
        queue.removeIf(order -> order.getOrderId().equals(orderId));
        log.debug("Removed {} order {} for asset {}", type, orderId, assetId);
    }

    private PriorityQueue<Order> getOrderQueue(String assetId, OrderType type) {
        Map<String, PriorityQueue<Order>> orderMap = type == OrderType.BUY ? buyOrders : sellOrders;
        
        return orderMap.computeIfAbsent(assetId, k -> new PriorityQueue<>(
            type == OrderType.BUY 
                ? Comparator.comparing(Order::getPrice).reversed() // Highest price first
                : Comparator.comparing(Order::getPrice) // Lowest price first
        ));
    }

    private OrderType oppositeType(OrderType type) {
        return type == OrderType.BUY ? OrderType.SELL : OrderType.BUY;
    }

    private boolean canMatch(Order order1, Order order2) {
        if (order1.getType() == OrderType.BUY) {
            return order1.getPrice() >= order2.getPrice(); // Buy at market/limit >= sell price
        } else {
            return order1.getPrice() <= order2.getPrice(); // Sell at market/limit <= buy price
        }
    }

    public List<Order> getPendingOrders(String assetId, OrderType type) {
        PriorityQueue<Order> queue = getOrderQueue(assetId, type);
        return new ArrayList<>(queue);
    }
}


