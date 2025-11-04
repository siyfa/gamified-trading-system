package com.trading.system.repository;

import com.trading.system.domain.Order;
import org.springframework.stereotype.Repository;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Repository
public class InMemoryOrderRepository implements OrderRepository {
    private final Map<String, Order> orders = new ConcurrentHashMap<>();
    private final Map<String, List<String>> userOrders = new ConcurrentHashMap<>(); // userId -> orderIds
    private final Map<String, List<String>> assetOrders = new ConcurrentHashMap<>(); // assetId -> orderIds

    @Override
    public Order save(Order order) {
        String orderId = order.getOrderId();
        Order previous = orders.get(orderId);

        // Upsert in main store
        orders.put(orderId, order);

        // Maintain user index without duplicates
        userOrders.computeIfAbsent(order.getUserId(), k -> new ArrayList<>());
        List<String> userIndex = userOrders.get(order.getUserId());
        if (!userIndex.contains(orderId)) {
            userIndex.add(orderId);
        }

        // Maintain pending-by-asset index considering status transitions
        if (previous != null) {
            // If it was pending and is no longer pending, remove from pending index
            if (previous.isPending() && !order.isPending()) {
                List<String> prevList = assetOrders.get(previous.getAssetId());
                if (prevList != null) {
                    prevList.remove(orderId);
                    if (prevList.isEmpty()) {
                        assetOrders.remove(previous.getAssetId());
                    }
                }
            }
            // If it was not pending and is now pending, add to pending index
            if (!previous.isPending() && order.isPending()) {
                assetOrders.computeIfAbsent(order.getAssetId(), k -> new ArrayList<>());
                List<String> list = assetOrders.get(order.getAssetId());
                if (!list.contains(orderId)) {
                    list.add(orderId);
                }
            }
            // If still pending and same asset, ensure single entry
            if (previous.isPending() && order.isPending()) {
                assetOrders.computeIfAbsent(order.getAssetId(), k -> new ArrayList<>());
                List<String> list = assetOrders.get(order.getAssetId());
                // Remove any duplicates then add single
                list.removeIf(id -> id.equals(orderId));
                list.add(orderId);
            }
            // If asset changed (unlikely), clean old asset index
            if (!previous.getAssetId().equals(order.getAssetId())) {
                List<String> prevList = assetOrders.get(previous.getAssetId());
                if (prevList != null) {
                    prevList.remove(orderId);
                    if (prevList.isEmpty()) {
                        assetOrders.remove(previous.getAssetId());
                    }
                }
                if (order.isPending()) {
                    assetOrders.computeIfAbsent(order.getAssetId(), k -> new ArrayList<>()).add(orderId);
                }
            }
        } else {
            // New order
            if (order.isPending()) {
                assetOrders.computeIfAbsent(order.getAssetId(), k -> new ArrayList<>());
                List<String> list = assetOrders.get(order.getAssetId());
                if (!list.contains(orderId)) {
                    list.add(orderId);
                }
            }
        }

        return order;
    }

    @Override
    public Optional<Order> findById(String orderId) {
        return Optional.ofNullable(orders.get(orderId));
    }

    @Override
    public List<Order> findByUserId(String userId) {
        List<String> orderIds = userOrders.getOrDefault(userId, Collections.emptyList());
        return orderIds.stream()
                .distinct()
                .map(orders::get)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }

    @Override
    public List<Order> findPendingOrdersByAsset(String assetId) {
        List<String> orderIds = assetOrders.getOrDefault(assetId, Collections.emptyList());
        return orderIds.stream()
                .map(orders::get)
                .filter(Objects::nonNull)
                .filter(Order::isPending)
                .collect(Collectors.toList());
    }

    @Override
    public List<Order> findAll() {
        return new ArrayList<>(orders.values());
    }
}


