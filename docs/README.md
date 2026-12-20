# ledger-error-engine

Java 25 mini-project demonstrating production-grade exception handling, cause chaining, `AutoCloseable` cleanup with suppressed exceptions, domain/state guards, and log-once boundary mapping.

## Run Tests

```bash
mvn -U clean test
```

## Error Codes

| Code | HTTP Hint | Meaning|
|------|-----------|---------|
| LEDGER_401 | 401 | Missing/invalid auth |
| LEDGER_400 | 400 | Invalid request / amount |
| LEDGER_404 | 404 | Account not found |
| LEDGER_409 | 409 | Duplicate transaction |
| LEDGER_422 | 422 | Ingestion/parse failure |
| LEDGER_500 | 500 | Unhandled error|