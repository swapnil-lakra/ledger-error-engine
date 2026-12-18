package main.java.com.ledger.faultengine.exception;

public class InvalidRequestException extends LedgerException {
    public InvalidRequestException(String message){
        super(ErrorCode.INVALID_REQUEST, message);
    }

    public InvalidRequestException(String message, Throwable cause){
        super(ErrorCode.INVALID_REQUEST, message, cause);
    }
}
