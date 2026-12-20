package com.ledger.faultengine.api;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import org.junit.jupiter.api.Test;

import com.ledger.faultengine.exception.ErrorCode;
import com.ledger.faultengine.exception.LedgerIngestionException;
import com.ledger.faultengine.logging.AuditLogger;

public class ErrorResponseMapperTest {
    
    @Test
    void mapsLedgerExceptionToSafeContractWithoutLeakingInternalDetails(){
        ErrorResponseMapper mapper = 
            new ErrorResponseMapper(
                new AuditLogger(
                    ErrorResponseMapperTest.class
                ));

        LedgerIngestionException ex = new LedgerIngestionException(
            "Secret internal CSV line 42: DB_HOST=10.0.0.5",
            new NumberFormatException("bad int")
        );

        ErrorRespose respose = mapper.mapAndLog("corr-123", ex);
        assertEquals("corr-123", respose.correlationId());
        assertEquals(ErrorCode.INGESTION_FAILED.code(), respose.code());
        assertEquals(422, respose.status());
        assertEquals(ErrorCode.INGESTION_FAILED.defaultSafeMessage(), respose.message());
        assertFalse(respose.message().contains("10.0.0.5"));
    }
}
