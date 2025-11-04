package com.trading.system.events;

import com.trading.system.service.TradingEngine;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

@Component
public class OrderProcessingListener {
    private static final Logger log = LoggerFactory.getLogger(OrderProcessingListener.class);

    private final TradingEngine tradingEngine;

    public OrderProcessingListener(TradingEngine tradingEngine) {
        this.tradingEngine = tradingEngine;
    }

    @Async
    @EventListener
    public void onOrderSubmitted(OrderSubmittedEvent event) {
        log.info("Async processing started for order {}", event.orderId());
        tradingEngine.processPendingOrder(event.orderId());
        log.info("Async processing completed for order {}", event.orderId());
    }
}


