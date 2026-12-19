package main.java.com.ledger.faultengine.service;

import java.util.Optional;

import main.java.com.ledger.faultengine.io.RawSettlementRecord;

public interface  BatchRepository {
    
    enum BatchStatus {
        OPEN,
        CLOSED
    }

    BatchStatus getBatchStatus(String batchId);

    boolean accountExists(String accountId);

    Optional<RawSettlementRecord> findByTransactionId(String transactionId);

    void save(String batchId, RawSettlementRecord record);
}
