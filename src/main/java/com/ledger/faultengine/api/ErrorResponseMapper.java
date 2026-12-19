package com.ledger.faultengine.api;

import java.time.Instant;
import java.util.Objects;

import com.ledger.faultengine.exception.ErrorCode;
import com.ledger.faultengine.exception.LedgerException;
import com.ledger.faultengine.logging.AuditLogger;

public class ErrorResponseMapper {
    
    private final AuditLogger auditLogger;

    public ErrorResponseMapper(AuditLogger auditLogger){
        this.auditLogger = Objects
            .requireNonNull(
                auditLogger,
                "auditLogger must not be null"
            ); 
    }

    public ErrorRespose mapAndLog(String correlationId, Throwable throwable){
        String safeCorrelationId = Objects.requireNonNull(correlationId, "correlationId must not be null");

        if(throwable instanceof LedgerException ledgerEx){
            ErrorCode code = ledgerEx.getErrorCode();
            auditLogger.recordFailure(correlationId, code, ledgerEx.getMessage(), ledgerEx);
            return new ErrorRespose(
                safeCorrelationId,
                code.code(),
                code.httpStatusHint(),
                code.defaultSafeMessage(),
                Instant.now()
            );
        }

        if(throwable instanceof IllegalStateException stateEx){
            ErrorCode code = ErrorCode.INVALID_REQUEST;
            auditLogger.recordFailure(safeCorrelationId, code, stateEx.getMessage(), stateEx);
            return new ErrorRespose(
                safeCorrelationId,
                code.code(),
                409,
                "Batch is not in a valid state for ingestion",
                Instant.now()
            );
        }

        if(throwable instanceof IllegalArgumentException argEx){
            ErrorCode code = ErrorCode.INVALID_REQUEST;
            auditLogger.recordFailure(safeCorrelationId, code, argEx.getMessage(), argEx);
            return new ErrorRespose(
                safeCorrelationId,
                code.code(),
                code.httpStatusHint(),
                code.defaultSafeMessage(),
                Instant.now()
            );
        }

        ErrorCode fallback = ErrorCode.INTERNAL_ERROR;
        auditLogger.recordFailure(safeCorrelationId, fallback, "Unhandled failure", throwable);
        return new ErrorRespose(
            safeCorrelationId,
            fallback.code(),
            fallback.httpStatusHint(),
            fallback.defaultSafeMessage(), 
            Instant.now());
    }
}
