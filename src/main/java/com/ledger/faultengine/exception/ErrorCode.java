package main.java.com.ledger.faultengine.exception;

public enum ErrorCode {
    RESOURCES_NOT_FOUND("LEDGER_404", 404, "Requested ledger resource was not found"),
    INVALID_REQUEST("LEDGER_400", 400, "Settlement request failed validation"),
    DUPLICATE_RESOUCES("LEDGER_409", 409, "Duplicate settlement transaction detected"),
    UNAUTHORIZED("LEDGER_401", 401, "Caller is not authorized for this operation"),
    INGESTION_FAILED("LEDGER_422", 422, "Failed to ingest or parse settlement batch"),
    INTERNAL_ERROR("LEDGER_500", 500, "Unexpected ledger processing error");

    private final String code;
    private final int httpStatusHint;
    private final String defaultSafeMessage;

    ErrorCode(String code, int httpStatusHint, String defaultSafeMessage){
        this.code = code;
        this.httpStatusHint = httpStatusHint;
        this.defaultSafeMessage = defaultSafeMessage;
    }

    public String code(){
        return code;
    }

    public int httpStatusHint(){
        return httpStatusHint;
    }

    public String defaultSafeMessage(){
        return defaultSafeMessage;
    }
}
