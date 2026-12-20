package com.ledger.faultengine.io;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.Reader;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import com.ledger.faultengine.exception.LedgerIngestionException;

public class SettlementBatchReader implements AutoCloseable {
    
    private final BufferedReader reader;
    private boolean closed;

    public SettlementBatchReader(Reader sourceReader){
        Objects.requireNonNull(sourceReader, "sourceReader must not be null");
        this.reader = (sourceReader instanceof BufferedReader buffered)
            ? buffered : new BufferedReader(sourceReader);
    }

    public List<RawSettlementRecord> readAll(){
        List<RawSettlementRecord> records = new ArrayList<>();
        int lineNumber = 0;

        try{
            String line;
            while((line = reader.readLine()) != null){
                lineNumber++;
                if(line.isBlank()){
                    continue;
                }
                records.add(parseLine(line, lineNumber));
            }
            return List.copyOf(records);
        } catch (IOException ex){
            throw new LedgerIngestionException("Failed reading settlement batch at line " + lineNumber,
                    ex);
        } catch (IllegalArgumentException | IndexOutOfBoundsException ex){
            throw new LedgerIngestionException(
                "Malformed settlement record at line " + lineNumber,
                ex
            );
        }
    }

    private RawSettlementRecord parseLine(String line, int lineNumber){
        String[] parts = line.split(",",-1);
        if(parts.length != 3){
            throw new IllegalArgumentException(
                "Expected 3 CSV columns (txId,accountId,amount) at line " + lineNumber
            );
        }

        String txId = parts[0].trim();
        String accountId = parts[1].trim();
        String rawAmount = parts[2].trim();

        if(txId.isEmpty() || accountId.isEmpty() || rawAmount.isEmpty()){
            throw new IllegalArgumentException(
                "Blank field detected in settlement record at line " + lineNumber
            );
        }

        BigDecimal amount = new BigDecimal(rawAmount);
        return new RawSettlementRecord(txId, accountId, amount);
    }

    @Override
    public void close() throws IOException {
        if(closed){
            return;
        }

        closed = true;
        reader.close();
    }

}
