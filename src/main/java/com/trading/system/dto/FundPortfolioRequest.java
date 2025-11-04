package com.trading.system.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

public record FundPortfolioRequest(
    @NotNull(message = "Amount is required")
    @DecimalMin(value = "0.01", message = "Amount must be at least 0.01")
    @jakarta.validation.constraints.DecimalMax(value = "999999999.99", message = "Amount cannot exceed 999,999,999.99")
    Double amount
) {}

