package com.ledger.faultengine.cli;

import java.io.StringReader;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import com.ledger.faultengine.api.ErrorResponseMapper;
import com.ledger.faultengine.api.SettlementController;
import com.ledger.faultengine.io.RawSettlementRecord;
import com.ledger.faultengine.io.SettlementBatchReader;
import com.ledger.faultengine.logging.AuditLogger;
import com.ledger.faultengine.service.BatchRepository;
import com.ledger.faultengine.service.LedgerValidator;
import com.ledger.faultengine.service.SettlementService;
import com.ledger.faultengine.service.BatchRepository.BatchStatus;

public class SettlementCliRunner {
    public static void main(String[] args) {
        
        BatchRepository repository = new InMemoryBatchRepository(
               BatchStatus.OPEN,
               Set.of("ACC-101", "ACC-102")
            );
        
        SettlementService service = new SettlementService(repository, new LedgerValidator());
        ErrorResponseMapper mapper = new ErrorResponseMapper(
            new AuditLogger(SettlementController.class)
        );
        SettlementController controller = new SettlementController(service, mapper);

        String csvPayload = """
                TX-1,ACC-101,500.00
                TX-2,ACC-102,1250.50
                """;
        
        SettlementController.ImportResult success = controller.handleImport(
            "BATCH-2026-12",
            "Bearer demo-token",
            () -> new SettlementBatchReader(new StringReader(csvPayload))
        );
        System.out.println("Success run: " + success);

        String malformedCsv = "TX-3,ACC-101,NOT_A_NUMBER\n";
        SettlementController.ImportResult failure = controller.handleImport(
            "BATCH-2026-12",
            "Bearer demo-token",
            () -> new SettlementBatchReader(new StringReader(malformedCsv))
        );
        System.out.println("Failure run:" + failure);
    }

    private static final class InMemoryBatchRepository implements BatchRepository {
        
        private final BatchStatus status;
        private final Set<String> accounts;
        private final Map<String, RawSettlementRecord> settled = new ConcurrentHashMap<>();

        private InMemoryBatchRepository(BatchStatus status, Set<String> accounts){
            this.status = status;
            this.accounts = accounts;
        }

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
            return Optional.ofNullable(settled.get(transactionId));
        }

        @Override
        public void save(String batchId, RawSettlementRecord record){
            settled.put(record.transactionId(), record);
        }
    }
}
