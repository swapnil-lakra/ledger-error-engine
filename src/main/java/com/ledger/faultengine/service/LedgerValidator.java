package main.java.com.ledger.faultengine.service;

import java.math.BigDecimal;
import java.util.Objects;

import main.java.com.ledger.faultengine.exception.InvalidRequestException;
import main.java.com.ledger.faultengine.io.RawSettlementRecord;
import main.java.com.ledger.faultengine.service.BatchRepository.BatchStatus;

public class LedgerValidator {
    
    public void validateBatchId(String batchId){
        if(batchId == null || batchId.isBlank()){
            throw new InvalidRequestException("batchId must not be blank");
        }
    }

    public void validateBatchOpen(String batchId, BatchRepository.BatchStatus status){
        Objects.requireNonNull(status, "status must not be null");

        if(status != BatchStatus.OPEN){
            throw new IllegalStateException(
                "Cannot ingest records into batch " + batchId + " with status " + status
            );
        }
    }

    public void validateRecord(RawSettlementRecord record){
        Objects.requireNonNull(record, "record must not be null");

        if(record.amount().compareTo(BigDecimal.ZERO) <= 0){
            throw new InvalidRequestException(
                "Settlement amount must be positive for txId=" + record.transactionId()
            );
        }
    }
}
