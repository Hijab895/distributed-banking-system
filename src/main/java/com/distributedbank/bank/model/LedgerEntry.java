package com.distributedbank.bank.model;
import com.distributedbank.common.BaseEntity;
import com.distributedbank.common.Money;
import com.distributedbank.transaction.stub.Transaction;

import java.time.LocalDateTime;
public class LedgerEntry extends BaseEntity {
    private final String entryId;
    private final Money amount;
    private final LocalDateTime timestamp;
    private LedgerEntry(String entryId, Money amount) {// private constructor to prevent direct instantiation
        super();
        this.entryId = entryId;
        this.amount = amount;
        this.timestamp = LocalDateTime.now();
    }
public static LedgerEntry fromTransction (Transaction transaction){// input  transaction object to convert into  ledger entry
    if (transaction == null) {
        throw new IllegalArgumentException("Transaction cannot be null");
    }
    return new LedgerEntry(transaction.getId(), transaction.getAmount());
}
public String getDetails(){// output ledger entry details
    return "LedgerEntry ID: " + entryId + ", Amount: " + amount + ", Timestamp: " + timestamp;
}
}
