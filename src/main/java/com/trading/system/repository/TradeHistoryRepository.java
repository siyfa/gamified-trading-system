package com.trading.system.repository;

import com.trading.system.domain.ContractNote;
import java.util.List;

public interface TradeHistoryRepository {
    void save(ContractNote contractNote);
    List<ContractNote> findByUserId(String userId);
    List<ContractNote> findAll();
}


