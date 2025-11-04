package com.trading.system.repository;

import com.trading.system.domain.Asset;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public interface AssetRepository {
    Asset save(Asset asset);
    Optional<Asset> findById(String assetId);
    List<Asset> findAll();
    Map<String, Asset> findAllAsMap();
    boolean existsById(String assetId);
    void deleteById(String assetId);
}


