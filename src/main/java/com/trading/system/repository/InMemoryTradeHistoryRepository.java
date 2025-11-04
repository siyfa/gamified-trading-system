package com.trading.system.repository;

import com.trading.system.domain.ContractNote;
import org.springframework.stereotype.Repository;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class InMemoryTradeHistoryRepository implements TradeHistoryRepository {
    private final List<ContractNote> tradeHistory = Collections.synchronizedList(new ArrayList<>());
    private final Map<String, List<ContractNote>> userTrades = new ConcurrentHashMap<>();

    @Override
    public void save(ContractNote contractNote) {
        tradeHistory.add(contractNote);
        userTrades.computeIfAbsent(contractNote.userId(), k -> new ArrayList<>())
                  .add(contractNote);
    }

    @Override
    public List<ContractNote> findByUserId(String userId) {
        return new ArrayList<>(userTrades.getOrDefault(userId, Collections.emptyList()));
    }

    @Override
    public List<ContractNote> findAll() {
        return new ArrayList<>(tradeHistory);
    }
}


