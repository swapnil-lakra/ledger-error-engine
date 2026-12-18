package main.java.com.ledger.faultengine.exception;

import java.util.Objects;

public class LedgerException extends RuntimeException {
    
    private final ErrorCode errorCode;

    public LedgerException(ErrorCode errorCode, String message){
        super(requireMessage(message));
        this.errorCode = Objects.requireNonNull(errorCode,"errorCode must not be null");
    }

    public LedgerException(ErrorCode errorCode, String message, Throwable cause){
        super(requireMessage(message));
        this.errorCode = Objects.requireNonNull(errorCode, "errorCode must not be null");
    }

    public ErrorCode getErrorCode(){
        return errorCode;
    }

    private static String requireMessage(String message){
        if(message == null || message.isBlank()){
            throw new IllegalArgumentException("Exception message must not be blank");
        }
        return message;
    }
}
