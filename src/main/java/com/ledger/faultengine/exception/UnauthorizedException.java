package main.java.com.ledger.faultengine.exception;

public class UnauthorizedException extends LedgerException {
    public UnauthorizedException(String message){
        super(ErrorCode.UNAUTHORIZED, message);
    }

    public UnauthorizedException(String message, Throwable causes){
        super(ErrorCode.UNAUTHORIZED, message, causes);
    }
}
