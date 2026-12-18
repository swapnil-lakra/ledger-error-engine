package main.java.com.ledger.faultengine.exception;

public class ResourceNotFoundException extends LedgerException {
    public ResourceNotFoundException(String message){
        super(ErrorCode.RESOURCES_NOT_FOUND, message);
    }

    public ResourceNotFoundException(String message, Throwable cause){
        super(ErrorCode.RESOURCES_NOT_FOUND, message, cause);
    }
}
