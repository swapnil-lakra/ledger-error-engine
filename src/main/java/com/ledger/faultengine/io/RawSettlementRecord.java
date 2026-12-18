package main.java.com.ledger.faultengine.io;

import java.math.BigDecimal;
import java.util.Objects;

public record RawSettlementRecord(
    String transactionId,
    String accountId,
    BigDecimal amount
) {
    public RawSettlementRecord{
        Objects.requireNonNull(transactionId, "transactionId must not be null");
        Objects.requireNonNull(accountId, "accountId must not be null");
        Objects.requireNonNull(amount, "amount must not be null");
    }
}
