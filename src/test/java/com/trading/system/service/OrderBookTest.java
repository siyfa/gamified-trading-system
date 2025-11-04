package com.trading.system.service;

import com.trading.system.domain.Order;
import com.trading.system.domain.OrderType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class OrderBookTest {
    private OrderBook orderBook;

    @BeforeEach
    void setUp() {
        orderBook = new OrderBook();
    }

    @Test
    void shouldMatchBuyAndSellOrders() {
        Order buyOrder = new Order("buy1", "user1", "asset1", OrderType.BUY, 10, 100.0);
        Order sellOrder = new Order("sell1", "user2", "asset1", OrderType.SELL, 10, 100.0);

        orderBook.addOrder(buyOrder);
        Optional<Order> match = orderBook.findMatchingOrder(sellOrder);

        assertTrue(match.isPresent());
        assertEquals("buy1", match.get().getOrderId());
    }

    @Test
    void shouldNotMatchOrdersWithDifferentAssets() {
        Order buyOrder = new Order("buy1", "user1", "asset1", OrderType.BUY, 10, 100.0);
        Order sellOrder = new Order("sell1", "user2", "asset2", OrderType.SELL, 10, 100.0);

        orderBook.addOrder(buyOrder);
        Optional<Order> match = orderBook.findMatchingOrder(sellOrder);

        assertFalse(match.isPresent());
    }

    @Test
    void shouldNotMatchOrdersWithIncompatiblePrices() {
        Order buyOrder = new Order("buy1", "user1", "asset1", OrderType.BUY, 10, 90.0);
        Order sellOrder = new Order("sell1", "user2", "asset1", OrderType.SELL, 10, 110.0);

        orderBook.addOrder(buyOrder);
        Optional<Order> match = orderBook.findMatchingOrder(sellOrder);

        assertFalse(match.isPresent());
    }

    @Test
    void shouldMatchWhenBuyPriceIsHigherThanSellPrice() {
        Order buyOrder = new Order("buy1", "user1", "asset1", OrderType.BUY, 10, 110.0);
        Order sellOrder = new Order("sell1", "user2", "asset1", OrderType.SELL, 10, 100.0);

        orderBook.addOrder(buyOrder);
        Optional<Order> match = orderBook.findMatchingOrder(sellOrder);

        assertTrue(match.isPresent());
    }

    @Test
    void shouldRemoveMatchedOrderFromBook() {
        Order buyOrder = new Order("buy1", "user1", "asset1", OrderType.BUY, 10, 100.0);
        Order sellOrder = new Order("sell1", "user2", "asset1", OrderType.SELL, 10, 100.0);

        orderBook.addOrder(buyOrder);
        Optional<Order> match = orderBook.findMatchingOrder(sellOrder);

        assertTrue(match.isPresent());
        Order matched = match.get();
        orderBook.removeOrder(matched.getAssetId(), matched.getType(), matched.getOrderId());

        Optional<Order> secondMatch = orderBook.findMatchingOrder(sellOrder);
        assertFalse(secondMatch.isPresent());
    }

    @Test
    void shouldNotMatchNonPendingOrders() {
        Order buyOrder = new Order("buy1", "user1", "asset1", OrderType.BUY, 10, 100.0);
        buyOrder.markAsFilled();
        Order sellOrder = new Order("sell1", "user2", "asset1", OrderType.SELL, 10, 100.0);

        orderBook.addOrder(buyOrder);
        Optional<Order> match = orderBook.findMatchingOrder(sellOrder);

        assertFalse(match.isPresent());
    }
}

