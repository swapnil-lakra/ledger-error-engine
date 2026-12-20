package com.ledger.faultengine.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.StringReader;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import org.junit.jupiter.api.Test;

import com.ledger.faultengine.exception.DuplicateResourceException;
import com.ledger.faultengine.exception.InvalidRequestException;
import com.ledger.faultengine.exception.ResourceNotFoundException;
import com.ledger.faultengine.exception.UnauthorizedException;
import com.ledger.faultengine.io.RawSettlementRecord;
import com.ledger.faultengine.io.SettlementBatchReader;

public class SettlementServiceGuardsTest {
    
    @Test
    void rejectsMissingBearerToken(){
        SettlementService service = new SettlementService(stubRepo(BatchRepository.BatchStatus.OPEN), new LedgerValidator());
        assertThrows(
            UnauthorizedException.class,
            () -> service.importBatch("B-1", "Invalid", () -> reader("TX-1,ACC-101,10.00\n"))); 
    }

    @Test
    void rejectsClosedBatchWithIllegalState(){
        SettlementService service = new SettlementService(stubRepo(BatchRepository.BatchStatus.CLOSED), new LedgerValidator());
        assertThrows(
            IllegalStateException.class,
            () -> service.importBatch("B-1", "Bearer ok", () -> reader("TX-1,ACC-101,10.00\n")) 
        );
    }

    @Test
    void rejectsNonPositiveAmount(){
        SettlementService service = new SettlementService(stubRepo(BatchRepository.BatchStatus.OPEN), new LedgerValidator());
        assertThrows(
            InvalidRequestException.class, 
            () -> service.importBatch("B-1", "Bearer ok", () -> reader("TX-1,ACC-101,0.00\n")));
    }

    @Test
    void rejectsUnknownAmount(){
        SettlementService service = new SettlementService(stubRepo(BatchRepository.BatchStatus.OPEN), new LedgerValidator());
        assertThrows(
            ResourceNotFoundException.class, 
            () -> service.importBatch("B-1", "Bearer ok", () -> reader("TX-1,ACC-999,10.00\n")));
    }

    @Test
    void rejectsDuplicateTransactionId(){
        BatchRepository repo = stubRepo(BatchRepository.BatchStatus.OPEN);
        SettlementService service = new SettlementService(repo, new LedgerValidator());

        int count = service.importBatch("B-1", "Bearer ok", () -> reader("TX-1,ACC-101,10.00\n"));
        assertEquals(1, count);
        assertThrows(
            DuplicateResourceException.class,
            () -> service.importBatch("B-1", "Bearer ok", () -> reader("TX-1,ACC-101,10.00\n"))
        );
    }

    public static SettlementBatchReader reader(String csv){
        return new SettlementBatchReader(new StringReader(csv));
    }

    private static BatchRepository stubRepo(BatchRepository.BatchStatus status){
        Map<String, RawSettlementRecord> saved = new HashMap<>();
        Set<String> accounts = Set.of("ACC-101", "ACC-102");

        return new BatchRepository() {
            
            @Override
            public BatchStatus getBatchStatus(String batchId){
                return status;
            }

            @Override
            public boolean accountExists(String accountId){
                return accounts.contains(accountId);
            }

            @Override
            public Optional<RawSettlementRecord> findByTransactionId(String transactionId){
                return Optional.ofNullable(saved.get(transactionId));
            }

            @Override
            public void save(String batchId, RawSettlementRecord record){
                saved.put(record.transactionId(), record);
            }

        };
    }
}
