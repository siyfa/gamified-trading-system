package com.trading.system.config;

import com.trading.system.domain.Asset;
import com.trading.system.domain.AssetType;
import com.trading.system.repository.AssetRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;
import java.util.List;
import java.util.UUID;

@Component
public class AssetDataLoader {
    private static final Logger log = LoggerFactory.getLogger(AssetDataLoader.class);

    private final AssetRepository assetRepository;

    public AssetDataLoader(AssetRepository assetRepository) {
        this.assetRepository = assetRepository;
    }

    @PostConstruct
    public void seedAssets() {
        if (!assetRepository.findAll().isEmpty()) {
            return;
        }

        List<Asset> defaults = List.of(
            // Nigeria (NGX) equities only
            new Asset(UUID.randomUUID().toString(), "Dangote Cement (DANGCEM)", AssetType.STOCK, 740.00),
            new Asset(UUID.randomUUID().toString(), "MTN Nigeria (MTNN)", AssetType.STOCK, 260.00),
            new Asset(UUID.randomUUID().toString(), "Guaranty Trust Holding (GTCO)", AssetType.STOCK, 40.50),
            new Asset(UUID.randomUUID().toString(), "Zenith Bank (ZENITHBANK)", AssetType.STOCK, 38.20),
            new Asset(UUID.randomUUID().toString(), "BUA Cement (BUACEMENT)", AssetType.STOCK, 142.00),
            new Asset(UUID.randomUUID().toString(), "Nigerian Breweries (NB)", AssetType.STOCK, 33.75),
            new Asset(UUID.randomUUID().toString(), "Seplat Energy (SEPLAT)", AssetType.STOCK, 2800.00),
            new Asset(UUID.randomUUID().toString(), "Airtel Africa (AIRTELAFRI)", AssetType.STOCK, 1800.00)
        );

        defaults.forEach(assetRepository::save);
        log.info("Seeded {} default assets into in-memory repository", defaults.size());
    }
}
