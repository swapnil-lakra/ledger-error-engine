package main.java.com.ledger.faultengine.service;

import java.util.List;
import java.util.Objects;
import java.util.function.Supplier;

import main.java.com.ledger.faultengine.exception.DuplicateResourceException;
import main.java.com.ledger.faultengine.exception.InvalidRequestException;
import main.java.com.ledger.faultengine.exception.ResourceNotFoundException;
import main.java.com.ledger.faultengine.exception.UnauthorizedException;
import main.java.com.ledger.faultengine.io.RawSettlementRecord;
import main.java.com.ledger.faultengine.io.SettlementBatchReader;

public class SettlementService {
    
    private final BatchRepository repository;
    private final LedgerValidator validator;

    public SettlementService(
        BatchRepository repository,
        LedgerValidator validator){
        this.repository = Objects.requireNonNull(repository, "repository must not be null");
        this.validator = Objects.requireNonNull(validator, "validator must not be null");
    }

    public int importBatch(
        String batchId,
        String authToken,
        Supplier<SettlementBatchReader> readerSupplier
    ){
        authorize(authToken);
        validator.validateBatchId(batchId);
        Objects.requireNonNull(readerSupplier, "readerSupplier must not be null");

        BatchRepository.BatchStatus status = repository.getBatchStatus(batchId);
        validator.validateBatchOpen(batchId, status);

        List<RawSettlementRecord> records;
        try(SettlementBatchReader reader = readerSupplier.get()){
            Objects.requireNonNull(reader, "readerSupplier returned null reader");
            records = reader.readAll();
        }catch(Exception ex){
            if(ex instanceof RuntimeException runtimeEx){
                throw runtimeEx;
            }
            throw new InvalidRequestException("Failed to close settlement batch reader", ex);
        }

        for(RawSettlementRecord record : records){
            validator.validateRecord(record);
            ensureAccountExists(record.accountId());
            ensureNotDuplicate(record.transactionId());
            repository.save(batchId, record);
        }

        return records.size();
    }

    private void authorize(String authToken){
        if(authToken == null || authToken.isBlank() || !authToken.startsWith("Bearer ")){
            throw new UnauthorizedException("Missing or invalid authorization token");
        }
    }

    private void ensureAccountExists(String accountId){
        boolean exists = repository.accountExists(accountId);
        if(!exists){
            throw new ResourceNotFoundException("Ledger account not found: " + accountId);
        }
    }

    private void ensureNotDuplicate(String transactionId){
        repository.findByTransactionId(transactionId).ifPresent(existing -> {
            throw new DuplicateResourceException(
                "Duplicate transactionId already settled: " + existing.transactionId()
            );
        });
    }
}
