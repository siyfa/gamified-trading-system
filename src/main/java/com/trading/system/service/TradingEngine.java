package com.trading.system.service;

import com.trading.system.domain.*;
import com.trading.system.repository.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Trading engine that processes orders, matches them, and executes trades.
 * Handles contract note generation and portfolio updates.
 */
@Service
public class TradingEngine {
    private static final Logger log = LoggerFactory.getLogger(TradingEngine.class);
    
    private static final double TRADING_FEE_RATE = 0.001; // 0.1% fee
    private static final double PRICE_MATCH_THRESHOLD = 0.05; // 5% deviation acceptable for price matching
    
    private final OrderRepository orderRepository;
    private final AssetRepository assetRepository;
    private final PortfolioRepository portfolioRepository;
    private final TradeHistoryRepository tradeHistoryRepository;
    private final OrderBook orderBook;
    private final GamificationService gamificationService;
    private final RankingService rankingService;
    private final UserRepository userRepository;

    public TradingEngine(
            OrderRepository orderRepository,
            AssetRepository assetRepository,
            PortfolioRepository portfolioRepository,
            TradeHistoryRepository tradeHistoryRepository,
            OrderBook orderBook,
            GamificationService gamificationService,
            RankingService rankingService,
            UserRepository userRepository) {
        this.orderRepository = orderRepository;
        this.assetRepository = assetRepository;
        this.portfolioRepository = portfolioRepository;
        this.tradeHistoryRepository = tradeHistoryRepository;
        this.orderBook = orderBook;
        this.gamificationService = gamificationService;
        this.rankingService = rankingService;
        this.userRepository = userRepository;
    }

    public Order processOrder(String userId, String assetId, OrderType type, int quantity, double price) {
        log.info("Processing {} order: user={}, asset={}, quantity={}, price={}", 
                 type, userId, assetId, quantity, price);

        // Validate asset exists
        assetRepository.findById(assetId)
                .orElseThrow(() -> new IllegalArgumentException("Asset not found: " + assetId));

        // Validate funds/assets BEFORE creating order (throw exception if insufficient)
        // This prevents order creation if user doesn't have sufficient funds/assets
        validateOrderBeforeSubmission(userId, assetId, type, quantity, price);

        // Create order with PENDING status
        String orderId = UUID.randomUUID().toString();
        Order order = new Order(orderId, userId, assetId, type, quantity, price);
        orderRepository.save(order);
        log.debug("Order {} created with PENDING status", orderId);

        // Return PENDING order immediately (async processing will handle fill/reject)
        return order;
    }

    /**
     * Processes a previously created PENDING order asynchronously.
     */
    public void processPendingOrder(String orderId) {
        orderRepository.findById(orderId).ifPresent(order -> {
            if (!order.isPending()) {
                return;
            }
            Asset asset = assetRepository.findById(order.getAssetId())
                    .orElseThrow(() -> new IllegalArgumentException("Asset not found: " + order.getAssetId()));

            // Price validation determines rejection vs fill
            if (!isPriceAcceptable(order, asset)) {
                order.markAsRejected();
                orderRepository.save(order);
                log.warn("Order {} rejected asynchronously due to price mismatch", orderId);
                return;
            }

            // Try to match then execute
            Optional<Order> matchedOrder = orderBook.findMatchingOrder(order);
            if (matchedOrder.isPresent()) {
                executeTrade(order, matchedOrder.get(), asset);
            } else {
                executeOrderAtMarketPrice(order, asset);
            }
        });
    }

    private void executeTrade(Order buyOrder, Order sellOrder, Asset asset) {
        // Determine fill price (use the order that arrived first)
        double fillPrice = buyOrder.getTimestamp().isBefore(sellOrder.getTimestamp()) 
                ? buyOrder.getPrice() 
                : sellOrder.getPrice();
        
        int fillQuantity = Math.min(buyOrder.getQuantity(), sellOrder.getQuantity());
        
        // Mark orders as filled
        buyOrder.markAsFilled();
        sellOrder.markAsFilled();
        orderRepository.save(buyOrder);
        orderRepository.save(sellOrder);
        
        // Update portfolios
        updatePortfolioForTrade(buyOrder.getUserId(), asset.assetId(), OrderType.BUY, fillQuantity, fillPrice);
        updatePortfolioForTrade(sellOrder.getUserId(), asset.assetId(), OrderType.SELL, fillQuantity, fillPrice);
        
        // Generate contract notes
        ContractNote buyNote = generateContractNote(buyOrder, asset, fillQuantity, fillPrice);
        ContractNote sellNote = generateContractNote(sellOrder, asset, fillQuantity, fillPrice);
        
        tradeHistoryRepository.save(buyNote);
        tradeHistoryRepository.save(sellNote);
        
        // Only award gems when orders are FILLED
        awardGemsAndUpdateRanking(buyOrder.getUserId());
        awardGemsAndUpdateRanking(sellOrder.getUserId());
        
        log.info("Trade executed: {} units of {} at {} (buyer: {}, seller: {})", 
                 fillQuantity, asset.assetId(), fillPrice, buyOrder.getUserId(), sellOrder.getUserId());
    }

    /**
     * Validates if order price is acceptable compared to current asset price.
     * For BUY: order price should be close to or above current price (within threshold)
     * For SELL: order price should be close to or below current price (within threshold)
     */
    private boolean isPriceAcceptable(Order order, Asset asset) {
        double currentPrice = asset.currentPrice();
        double orderPrice = order.getPrice();
        double acceptableDeviation = currentPrice * PRICE_MATCH_THRESHOLD;
        
        if (order.getType() == OrderType.BUY) {
            // For BUY: price should be close to current price (within threshold) or higher
            // Reject if price is way below current price (more than threshold below)
            return orderPrice >= (currentPrice - acceptableDeviation);
        } else {
            // For SELL: price should be close to current price (within threshold) or lower
            // Reject if price is way above current price (more than threshold above)
            return orderPrice <= (currentPrice + acceptableDeviation);
        }
    }

    /**
     * Executes order at the order price (since it's already validated as acceptable).
     * Only executes and awards gems if order is filled.
     */
    private void executeOrderAtMarketPrice(Order order, Asset asset) {
        // Execute at order price (already validated to be within acceptable range)
        double executionPrice = order.getPrice();
        int fillQuantity = order.getQuantity();
        
        // Validate again before execution (cash/asset availability might have changed)
        try {
            validateOrderExecution(order, asset);
        } catch (IllegalArgumentException e) {
            // If validation fails at execution time, mark as rejected
            order.markAsRejected();
            orderRepository.save(order);
            log.warn("Order {} rejected at execution: {}", order.getOrderId(), e.getMessage());
            return; // Don't execute, don't award gems
        }
        
        // Mark as filled and execute
        order.markAsFilled();
        orderRepository.save(order);
        
        updatePortfolioForTrade(order.getUserId(), asset.assetId(), order.getType(), fillQuantity, executionPrice);
        
        ContractNote contractNote = generateContractNote(order, asset, fillQuantity, executionPrice);
        tradeHistoryRepository.save(contractNote);
        
        // Only award gems when order is FILLED
        awardGemsAndUpdateRanking(order.getUserId());
        
        log.info("Trade executed: {} units of {} at {} for user {} (order price was acceptable)", 
                 fillQuantity, asset.assetId(), executionPrice, order.getUserId());
    }

    private void validateOrderBeforeSubmission(String userId, String assetId, OrderType type, int quantity, double price) {
        Portfolio portfolio = portfolioRepository.findByUserId(userId)
                .orElseThrow(() -> new IllegalStateException("Portfolio not found for user: " + userId));

        if (type == OrderType.SELL) {
            if (!portfolio.hasAsset(assetId, quantity)) {
                throw new IllegalArgumentException(
                    "Insufficient assets to sell. Asset: " + assetId + 
                    ", Required: " + quantity
                );
            }
        } else if (type == OrderType.BUY) {
            double totalCost = quantity * price;
            double fees = totalCost * TRADING_FEE_RATE;
            double totalRequired = totalCost + fees;
            
            if (!portfolio.hasSufficientCash(totalRequired)) {
                throw new IllegalArgumentException(
                    "Insufficient cash balance. Required: " + totalRequired + 
                    ", Available: " + portfolio.getCashBalance()
                );
            }
        }
    }

    private void validateOrderExecution(Order order, Asset asset) {
        Portfolio portfolio = portfolioRepository.findByUserId(order.getUserId())
                .orElseThrow(() -> new IllegalStateException("Portfolio not found for user: " + order.getUserId()));

        if (order.getType() == OrderType.SELL) {
            if (!portfolio.hasAsset(order.getAssetId(), order.getQuantity())) {
                throw new IllegalArgumentException(
                    "Insufficient assets to sell. Asset: " + order.getAssetId() + 
                    ", Required: " + order.getQuantity()
                );
            }
        } else if (order.getType() == OrderType.BUY) {
            double totalCost = order.getQuantity() * order.getPrice();
            double fees = totalCost * TRADING_FEE_RATE;
            double totalRequired = totalCost + fees;
            
            if (!portfolio.hasSufficientCash(totalRequired)) {
                throw new IllegalArgumentException(
                    "Insufficient cash balance. Required: " + totalRequired + 
                    ", Available: " + portfolio.getCashBalance()
                );
            }
        }
    }

    private void updatePortfolioForTrade(String userId, String assetId, OrderType type, int quantity, double price) {
        Portfolio portfolio = portfolioRepository.findByUserId(userId)
                .orElseThrow(() -> new IllegalStateException("Portfolio not found for user: " + userId));

        synchronized (portfolio) {
            if (type == OrderType.BUY) {
                double totalCost = quantity * price;
                double fees = totalCost * TRADING_FEE_RATE;
                double totalRequired = totalCost + fees;
                
                portfolio.deductCash(totalRequired);
                portfolio.addAsset(assetId, quantity);
                
                log.debug("Buy executed: deducted {} cash, added {} units of {}", totalRequired, quantity, assetId);
            } else {
                // SELL - add cash back to portfolio
                double totalValue = quantity * price;
                double fees = totalValue * TRADING_FEE_RATE;
                double netProceeds = totalValue - fees;
                
                portfolio.addCash(netProceeds);
                portfolio.removeAsset(assetId, quantity);
                
                log.debug("Sell executed: added {} cash, removed {} units of {}", netProceeds, quantity, assetId);
            }
            
            portfolioRepository.save(portfolio);
        }
    }

    private ContractNote generateContractNote(Order order, Asset asset, int fillQuantity, double fillPrice) {
        double totalValue = fillQuantity * fillPrice;
        double fees = totalValue * TRADING_FEE_RATE;
        
        String contractNoteId = UUID.randomUUID().toString();
        return new ContractNote(
            contractNoteId,
            order.getOrderId(),
            order.getUserId(),
            order.getAssetId(),
            order.getType(),
            fillQuantity,
            fillPrice,
            fees,
            Instant.now()
        );
    }

    private void awardGemsAndUpdateRanking(String userId) {
        userRepository.findById(userId).ifPresent(user -> {
            gamificationService.awardGemsForTrade(user);
            rankingService.updateRanks();
            log.debug("Awarded gems and updated ranking for user {}", userId);
        });
    }

    public List<ContractNote> getTradeHistory(String userId) {
        return tradeHistoryRepository.findByUserId(userId);
    }

    public List<Order> getOrdersForUser(String userId) {
        return orderRepository.findByUserId(userId);
    }
}

