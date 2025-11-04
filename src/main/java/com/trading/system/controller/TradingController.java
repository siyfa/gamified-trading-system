package com.trading.system.controller;

import com.trading.system.dto.ContractNoteResponse;
import com.trading.system.dto.OrderResponse;
import com.trading.system.dto.TradeOrderRequest;
import com.trading.system.dto.UserStatsResponse;
import com.trading.system.domain.ContractNote;
import com.trading.system.domain.Order;
import com.trading.system.domain.OrderStatus;
import com.trading.system.domain.User;
import com.trading.system.service.PortfolioService;
import com.trading.system.service.TradingEngine;
import com.trading.system.service.UserService;
import com.trading.system.repository.AssetRepository;
import com.trading.system.events.OrderSubmittedEvent;
import org.springframework.context.ApplicationEventPublisher;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Pattern;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import com.trading.system.util.ControllerUtils;
import com.trading.system.util.RejectionReasonUtil;
import com.trading.system.util.ValidationConstants;

import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/users/{userId}")
@Validated
public class TradingController {
    private final TradingEngine tradingEngine;
    private final UserService userService;
    private final PortfolioService portfolioService;
    private final AssetRepository assetRepository;
    private final ApplicationEventPublisher eventPublisher;

    public TradingController(
            TradingEngine tradingEngine,
            UserService userService,
            PortfolioService portfolioService,
            AssetRepository assetRepository,
            ApplicationEventPublisher eventPublisher) {
        this.tradingEngine = tradingEngine;
        this.userService = userService;
        this.portfolioService = portfolioService;
        this.assetRepository = assetRepository;
        this.eventPublisher = eventPublisher;
    }

    @PostMapping("/orders")
    public ResponseEntity<OrderResponse> submitOrder(
            @PathVariable 
            @Pattern(regexp = ValidationConstants.UUID_PATTERN,
                     message = "User ID " + ValidationConstants.UUID_MESSAGE)
            String userId,
            @Valid @RequestBody TradeOrderRequest request) {
        // Validate user exists
        ControllerUtils.validateUserExists(userService, userId);

        // Synchronous: validate funds/assets and create PENDING order
        Order order = tradingEngine.processOrder(
            userId,
            request.assetId(),
            request.type(),
            request.quantity(),
            request.price()
        );

        // Publish async event for processing (price validation, matching, fill/reject)
        eventPublisher.publishEvent(new OrderSubmittedEvent(order.getOrderId()));
        
        // Generate rejection reason if order was rejected (rare synchronously; typically set asynchronously)
        String rejectionReason = null;
        if (order.getStatus() == OrderStatus.REJECTED) {
            var assetOpt = assetRepository.findById(request.assetId());
            rejectionReason = RejectionReasonUtil.computeRejectionReason(order, assetOpt.orElse(null));
        }
        
        OrderResponse response = rejectionReason != null 
            ? OrderResponse.from(order, rejectionReason)
            : OrderResponse.from(order);
        
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/trades")
    public ResponseEntity<List<ContractNoteResponse>> getTradeHistory(
            @PathVariable 
            @Pattern(regexp = ValidationConstants.UUID_PATTERN,
                     message = "User ID " + ValidationConstants.UUID_MESSAGE)
            String userId) {
        // Validate user exists
        ControllerUtils.validateUserExists(userService, userId);

        List<ContractNote> trades = tradingEngine.getTradeHistory(userId);
        List<ContractNoteResponse> responses = trades.stream()
                .map(ContractNoteResponse::from)
                .collect(Collectors.toList());
        return ResponseEntity.ok(responses);
    }

    @GetMapping("/orders")
    public ResponseEntity<List<OrderResponse>> getOrders(
            @PathVariable
            @Pattern(regexp = ValidationConstants.UUID_PATTERN,
                     message = "User ID " + ValidationConstants.UUID_MESSAGE)
            String userId,
            @RequestParam(name = "status", required = false)
            String status) {
        // Validate user exists
        ControllerUtils.validateUserExists(userService, userId);

        // Fetch all user's orders
        List<Order> orders = tradingEngine.getOrdersForUser(userId);

        // Optional filter by status
        if (status != null && !status.isBlank()) {
            String normalized = status.trim().toUpperCase(Locale.ROOT);
            try {
                OrderStatus desired = OrderStatus.valueOf(normalized);
                orders = orders.stream()
                        .filter(o -> o.getStatus() == desired)
                        .collect(Collectors.toList());
            } catch (IllegalArgumentException ex) {
                throw new IllegalArgumentException("Invalid status. Allowed values: PENDING, FILLED, REJECTED, CANCELLED");
            }
        }

        List<OrderResponse> responses = orders.stream()
                .map(order -> {
                    if (order.getStatus() == OrderStatus.REJECTED) {
                        String reason = computeRejectionReason(order);
                        return OrderResponse.from(order, reason);
                    }
                    return OrderResponse.from(order);
                })
                .collect(Collectors.toList());
        return ResponseEntity.ok(responses);
    }

    private String computeRejectionReason(Order order) {
        return assetRepository.findById(order.getAssetId())
                .map(asset -> RejectionReasonUtil.computeRejectionReason(order, asset))
                .orElse("Asset not found");
    }

    @GetMapping("/stats")
    public ResponseEntity<UserStatsResponse> getUserStats(
            @PathVariable 
            @Pattern(regexp = ValidationConstants.UUID_PATTERN,
                     message = "User ID " + ValidationConstants.UUID_MESSAGE)
            String userId) {
        User user = ControllerUtils.validateUserExists(userService, userId);
        
        double portfolioValue = portfolioService.calculatePortfolioValue(userId);
        return ResponseEntity.ok(UserStatsResponse.from(user, portfolioValue));
    }
}


