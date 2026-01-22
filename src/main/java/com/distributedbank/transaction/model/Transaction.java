package com.distributedbank.transaction.model;

import com.distributedbank.common.BaseEntity;
import com.distributedbank.common.Money;
import com.distributedbank.account.model.Account; // Dependency (stub if not ready)

public abstract class Transaction extends BaseEntity {
    protected Money amount;
    protected TransactionState state;
    protected Account sourceAccount;
    protected Account destinationAccount;

    public Transaction(Money amount, Account sourceAccount, Account destinationAccount) {
        this.amount = amount;
        this.sourceAccount = sourceAccount;
        this.destinationAccount = destinationAccount;
        this.state = TransactionState.INITIATED;
        touch();
    }

    // Getters
    public Money getAmount() { return amount; }
    public TransactionState getState() { return state; }
    public Account getSourceAccount() { return sourceAccount; }
    public Account getDestinationAccount() { return destinationAccount; }

    protected void setState(TransactionState state) {
        this.state = state;
        touch();
    }

    public abstract void execute() throws Exception;

    public boolean isValid() {
        return amount.isPositive() && state == TransactionState.INITIATED;
    }

    public void fail(String reason) {
        setState(TransactionState.FAILED);
        AuditService.recordTransaction(this);

    }

    public void rollback() {
        setState(TransactionState.ROLLED_BACK);
    }
}