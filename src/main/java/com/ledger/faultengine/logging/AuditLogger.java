package com.ledger.faultengine.logging;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.ledger.faultengine.exception.ErrorCode;

public class AuditLogger {
    
    private final Logger delegate;

    public AuditLogger(Class<?> ownerType){
        this.delegate = LoggerFactory.getLogger(ownerType);
    }

    public void recordFailure(
        String correlationId,
        ErrorCode errorCode,
        String clientMessage,
        Throwable failure
    ){
        int suppressedCount = (failure == null) ? 0 : failure.getSuppressed().length;
        delegate.error(
            "correlationId={} errorCode={} suppressedCount={} message={}",
            correlationId,
            errorCode.code(),
            suppressedCount,
            clientMessage,
            failure
        );
    } 
}
