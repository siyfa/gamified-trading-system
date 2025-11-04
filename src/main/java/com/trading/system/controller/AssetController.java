package com.trading.system.controller;

import com.trading.system.domain.Asset;
import com.trading.system.dto.AssetRequest;
import com.trading.system.dto.AssetResponse;
import com.trading.system.repository.AssetRepository;
import com.trading.system.service.AssetPriceService;
import com.trading.system.util.ValidationConstants;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Pattern;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/assets")
@Validated
public class AssetController {
    private final AssetRepository assetRepository;
    private final AssetPriceService assetPriceService;

    public AssetController(AssetRepository assetRepository, AssetPriceService assetPriceService) {
        this.assetRepository = assetRepository;
        this.assetPriceService = assetPriceService;
    }

    @PostMapping
    public ResponseEntity<AssetResponse> createAsset(@Valid @RequestBody AssetRequest request) {
        String assetId = java.util.UUID.randomUUID().toString();
        Asset asset = new Asset(
            assetId,
            request.name(),
            request.type(),
            request.price()
        );
        assetRepository.save(asset);
        return ResponseEntity.status(HttpStatus.CREATED).body(AssetResponse.from(asset));
    }

    @GetMapping
    public ResponseEntity<List<AssetResponse>> getAllAssets() {
        List<AssetResponse> assets = assetRepository.findAll().stream()
                .map(AssetResponse::from)
                .collect(Collectors.toList());
        return ResponseEntity.ok(assets);
    }

    @GetMapping("/{assetId}")
    public ResponseEntity<AssetResponse> getAsset(
            @PathVariable 
            @Pattern(regexp = ValidationConstants.UUID_PATTERN,
                     message = "Asset ID " + ValidationConstants.UUID_MESSAGE)
            String assetId) {
        return assetRepository.findById(assetId)
                .map(asset -> ResponseEntity.ok(AssetResponse.from(asset)))
                .orElseThrow(() -> new IllegalArgumentException("Asset not found: " + assetId));
    }

    @PutMapping("/{assetId}/price")
    public ResponseEntity<AssetResponse> updateAssetPrice(
            @PathVariable 
            @Pattern(regexp = ValidationConstants.UUID_PATTERN,
                     message = "Asset ID " + ValidationConstants.UUID_MESSAGE)
            String assetId,
            @RequestParam 
            @jakarta.validation.constraints.DecimalMin(value = "0.01", message = "Price must be at least 0.01")
            @jakarta.validation.constraints.DecimalMax(value = "999999999.99", message = "Price cannot exceed 999,999,999.99")
            Double price) {
        assetPriceService.updateAssetPrice(assetId, price);
        return assetRepository.findById(assetId)
                .map(asset -> ResponseEntity.ok(AssetResponse.from(asset)))
                .orElseThrow(() -> new IllegalArgumentException("Asset not found: " + assetId));
    }
}


