package com.trading.system.controller;

import com.trading.system.dto.FundPortfolioRequest;
import com.trading.system.dto.PortfolioResponse;
import com.trading.system.service.PortfolioResponseMapper;
import com.trading.system.service.PortfolioService;
import com.trading.system.util.ValidationConstants;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Pattern;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/api/users/{userId}/portfolio")
@Validated
public class PortfolioController {
    private final PortfolioService portfolioService;

    public PortfolioController(PortfolioService portfolioService) {
        this.portfolioService = portfolioService;
    }

    @PostMapping
    public ResponseEntity<PortfolioResponse> createPortfolio(
            @PathVariable 
            @Pattern(regexp = ValidationConstants.UUID_PATTERN,
                     message = "User ID " + ValidationConstants.UUID_MESSAGE)
            String userId) {
        var portfolio = portfolioService.createPortfolio(userId);
        double totalValue = portfolioService.calculatePortfolioValue(userId);
        
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(PortfolioResponseMapper.toResponse(userId, portfolio, totalValue));
    }

    @GetMapping
    public ResponseEntity<PortfolioResponse> getPortfolio(
            @PathVariable 
            @Pattern(regexp = ValidationConstants.UUID_PATTERN,
                     message = "User ID " + ValidationConstants.UUID_MESSAGE)
            String userId) {
        // Validate user exists
        // Using portfolioService is not appropriate; this controller doesn't have userService.
        // We rely on portfolio existence check below which implies a valid user-id/portfolio mapping.
        return portfolioService.getPortfolio(userId)
                .map(portfolio -> {
                    double totalValue = portfolioService.calculatePortfolioValue(userId);
                    return ResponseEntity.ok(PortfolioResponseMapper.toResponse(userId, portfolio, totalValue));
                })
                .orElseThrow(() -> new IllegalArgumentException("Portfolio not found for user: " + userId));
    }

    @PostMapping("/fund")
    public ResponseEntity<PortfolioResponse> fundPortfolio(
            @PathVariable 
            @Pattern(regexp = ValidationConstants.UUID_PATTERN,
                     message = "User ID " + ValidationConstants.UUID_MESSAGE)
            String userId,
            @Valid @RequestBody FundPortfolioRequest request) {
        // Note: portfolioService will throw if portfolio not found (indirectly validating user/portfolio linkage)
        portfolioService.fundPortfolio(userId, request.amount());
        
        var portfolio = portfolioService.getPortfolio(userId)
                .orElseThrow(() -> new IllegalStateException("Portfolio not found after funding"));
        double totalValue = portfolioService.calculatePortfolioValue(userId);
        
        return ResponseEntity.ok(PortfolioResponseMapper.toResponse(userId, portfolio, totalValue));
    }
}


