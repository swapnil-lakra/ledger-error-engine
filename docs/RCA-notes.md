# RCA Drill: Swallowed Root Cause vs Correlated Boundary Failure

- **Failure Mode:** Malformed numeric amount in a settlement batch (`TX-3,ACC-101,NOT_A_NUMBER`).
- **Anti-Pattern:** Catching `NumberFormatException` inside `io/`, logging `e.printStackTrace()`, and returning an empty list—hiding failed settlements and multiplying duplicate logs.
- **Resolution in `ledger-error-engine`:** Wrap `NumberFormatException` as `cause` in `LedgerIngestionException`, propagate to the boundary, log once with `correlationId` and `suppressedCount`, and return a safe `ErrorResponse`.
