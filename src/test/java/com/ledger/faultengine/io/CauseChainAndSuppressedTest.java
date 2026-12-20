package com.ledger.faultengine.io;

import com.ledger.faultengine.exception.ErrorCode;
import com.ledger.faultengine.exception.LedgerIngestionException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.IOException;
import java.io.Reader;
import java.io.StringReader;
import java.math.BigDecimal;

public class CauseChainAndSuppressedTest {
    
    @Test
    void malformedAmountPreservesRootCause() throws IOException{
        String csv = "TX-1,ACC-101,NOT_A_NUMBER\n";
        try(SettlementBatchReader reader = new SettlementBatchReader(new StringReader(csv))){
            LedgerIngestionException ex = assertThrows(
                LedgerIngestionException.class,
                reader::readAll
            ); 
            assertEquals(ErrorCode.INGESTION_FAILED, ex.getErrorCode());
            assertInstanceOf(NumberFormatException.class, ex.getCause());
        }
    }

    @Test
    void tryWithResourcesCapturesSuppressedCloseException(){
        Reader failingReader = new Reader() {
            @Override
            public int read(char[] cbuf, int off, int len) throws IOException {
                throw new IOException("disk read failure");
            }

            @Override
            public void close() throws IOException {
                throw new IOException("close failure");
            }
        };

        LedgerIngestionException ex = assertThrows(
            LedgerIngestionException.class,
            () -> {
                try(SettlementBatchReader reader = new SettlementBatchReader(failingReader)){
                    reader.readAll();
                }
            }
        );

        assertInstanceOf(IOException.class, ex.getCause());
        assertEquals(1, ex.getSuppressed().length);
        assertInstanceOf(IOException.class, ex.getSuppressed()[0]);
        assertEquals("close failure", ex.getSuppressed()[0].getMessage());
    }

    @Test
    void validBatchParsesCleanly() throws IOException {
        String csv = "TX-1,ACC-101,250.75\n\nTX-2,ACC-102,100.00\n";
        try(SettlementBatchReader reader = new SettlementBatchReader(new StringReader(csv))){
            var records = reader.readAll();
            assertEquals(2, records.size());
            assertEquals(new BigDecimal("250.75"), records.get(0).amount());
        }
    }
}
