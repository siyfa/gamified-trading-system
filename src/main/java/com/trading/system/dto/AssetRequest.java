package com.trading.system.dto;

import com.trading.system.domain.AssetType;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record AssetRequest(
    @NotBlank(message = "Asset name is required")
    @Size(min = 1, max = 30, message = "Asset name must be between 1 and 30 characters")
    @Pattern(regexp = "^[a-zA-Z0-9\\s.,&()-]+$",
             message = "Asset name can only contain letters, numbers, spaces, and common punctuation")
    String name,
    
    @NotNull(message = "Asset type is required")
    AssetType type,
    
    @NotNull(message = "Price is required")
    @DecimalMin(value = "0.01", message = "Price must be at least 0.01")
    @DecimalMax(value = "999999999.99", message = "Price cannot exceed 999,999,999.99")
    Double price
) {}


