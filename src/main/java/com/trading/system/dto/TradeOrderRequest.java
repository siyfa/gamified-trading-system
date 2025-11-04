package com.trading.system.dto;

import com.trading.system.domain.OrderType;
import com.trading.system.util.ValidationConstants;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public record TradeOrderRequest(
    @NotBlank(message = "Asset ID is required")
    @Pattern(regexp = ValidationConstants.UUID_PATTERN,
             message = "Asset ID " + ValidationConstants.UUID_MESSAGE)
    String assetId,
    
    @NotNull(message = "Order type is required")
    OrderType type,
    
    @NotNull(message = "Quantity is required")
    @Min(value = 1, message = "Quantity must be at least 1")
    @Max(value = 1_000_000, message = "Quantity cannot exceed 1,000,000")
    Integer quantity,
    
    @NotNull(message = "Price is required")
    @DecimalMin(value = "0.01", message = "Price must be at least 0.01")
    @DecimalMax(value = "999999999.99", message = "Price cannot exceed 999,999,999.99")
    Double price
) {}


