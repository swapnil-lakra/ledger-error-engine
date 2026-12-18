package main.java.com.ledger.faultengine.exception;

public class DuplicateResourceException extends LedgerException {
    
    public DuplicateResourceException(String message){
        super(ErrorCode.DUPLICATE_RESOUCES, message);
    }

    public DuplicateResourceException(String message, Throwable cause){
        super(ErrorCode.DUPLICATE_RESOUCES, message, cause);
    }
}
