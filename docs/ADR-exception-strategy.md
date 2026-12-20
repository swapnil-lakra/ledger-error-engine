# ADR: Exception Handling, Cause Chaining, and Boundary Logging

## Decision
1. **Unchecked domain exceptions (`extends RuntimeException`):** `LedgerException` and its subclasses are unchecked so service signatures stay clean and Spring `@Transactional` rollback defaults remain compatible.
2. **Mandatory cause chaining:** I/O and parsing failures wrap the root `Throwable` inside `LedgerIngestionException` instead of swallowing or printing stack traces.
3. **Log-once-or-rethrow at the boundary:** `io/` and `service/` never call `Logger.error()` or `printStackTrace()`. `ErrorResponseMapper` logs once with a `correlationId` and `suppressedCount`.
4. **No `return` in `finally` / no empty `catch`:** Deterministic cleanup uses `try-with-resources` (`AutoCloseable`).
