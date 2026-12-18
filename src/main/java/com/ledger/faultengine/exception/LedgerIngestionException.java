package main.java.com.ledger.faultengine.exception;

import java.util.Objects;

public class LedgerIngestionException extends LedgerException {
    
    public LedgerIngestionException(String message, Throwable cause){
        super(
            ErrorCode.INGESTION_FAILED,
            message,
            Objects.requireNonNull(cause, "cause must not be null for ingestion failure")
        );
    }
}
