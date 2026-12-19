package com.ledger.faultengine.api;

import java.util.Objects;
import java.util.UUID;
import java.util.function.Supplier;

import com.ledger.faultengine.io.SettlementBatchReader;
import com.ledger.faultengine.service.SettlementService;

public class SettlementController {
    
    public record ImportResult(boolean success, int importedCount, ErrorRespose error){
        public static ImportResult ok(int count){
            return new ImportResult(true, count, null);
        }

        public static ImportResult fail(ErrorRespose error){
            return new ImportResult(false, 0, error);
        }
    }

    private final SettlementService service;
    private final ErrorResponseMapper errorMapper;

    public SettlementController(
        SettlementService service,
        ErrorResponseMapper errorMapper){
            this.service = Objects.requireNonNull(service, "service must not be null");
            this.errorMapper = Objects.requireNonNull(errorMapper, "errorMapper must not be null");
    }

    public ImportResult handleImport(
        String batchId,
        String authToken,
        Supplier<SettlementBatchReader> readerSupplier
    ){
        String correlationId = UUID.randomUUID().toString();
        try {
            int count = service.importBatch(batchId, authToken, readerSupplier);
            return ImportResult.ok(count);
        } catch (RuntimeException ex) {
            // TODO: handle exception
            ErrorRespose respose = errorMapper.mapAndLog(correlationId, ex);
            return ImportResult.fail(respose);
        }
    }
}
