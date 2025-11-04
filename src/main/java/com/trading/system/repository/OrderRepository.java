package com.trading.system.repository;

import com.trading.system.domain.Order;
import java.util.List;
import java.util.Optional;

public interface OrderRepository {
    Order save(Order order);
    Optional<Order> findById(String orderId);
    List<Order> findByUserId(String userId);
    List<Order> findPendingOrdersByAsset(String assetId);
    List<Order> findAll();
}


