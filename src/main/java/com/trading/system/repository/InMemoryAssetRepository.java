package com.trading.system.repository;

import com.trading.system.domain.Asset;
import org.springframework.stereotype.Repository;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class InMemoryAssetRepository implements AssetRepository {
    private final Map<String, Asset> assets = new ConcurrentHashMap<>();

    @Override
    public Asset save(Asset asset) {
        assets.put(asset.assetId(), asset);
        return asset;
    }

    @Override
    public Optional<Asset> findById(String assetId) {
        return Optional.ofNullable(assets.get(assetId));
    }

    @Override
    public List<Asset> findAll() {
        return new ArrayList<>(assets.values());
    }

    @Override
    public Map<String, Asset> findAllAsMap() {
        return new HashMap<>(assets);
    }

    @Override
    public boolean existsById(String assetId) {
        return assets.containsKey(assetId);
    }

    @Override
    public void deleteById(String assetId) {
        assets.remove(assetId);
    }
}


