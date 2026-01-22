package com.distributedbank.transaction.model;

import com.distributedbank.account.model.AccountState;
import com.distributedbank.concurrency.LockManager;
import com.distributedbank.common.Money;
import com.distributedbank.account.model.Account; // Dependency

public class IntraBankTransaction extends Transaction {

    public IntraBankTransaction(Money amount, Account source, Account destination) {
        super(amount, source, destination);
    }

    @Override
    public void execute() throws Exception {
        if (!isValid()) throw new Exception("Invalid transaction");

        setState(TransactionState.PENDING);

        String sourceId = sourceAccount.getId();
        String destId = destinationAccount.getId();

        String firstLock = sourceId.compareTo(destId) < 0 ? sourceId : destId;
        String secondLock = sourceId.compareTo(destId) < 0 ? destId : sourceId;

        LockManager.acquireLock(firstLock);
        LockManager.acquireLock(secondLock);

        try {
            sourceAccount.withdraw(getAmount());
            destinationAccount.deposit(getAmount());
            setState(TransactionState.COMPLETED);
        } catch (Exception e) {
            rollback();
            fail(e.getMessage());
            throw e;
        } finally {
            LockManager.releaseLock(secondLock);
            LockManager.releaseLock(firstLock);
        }
    }

    @Override
    public void rollback() {
        super.rollback();
        // Reverse: credit back source, withdraw from dest if needed
        sourceAccount.deposit(getAmount());
        destinationAccount.withdraw(getAmount());
    }

    @Override
    public boolean isValid() {
        return super.isValid()
                && sourceAccount.getBalance().compareTo(getAmount()) >= 0
                && sourceAccount.getState() == AccountState.ACTIVE
                && destinationAccount.getState() == AccountState.ACTIVE;
    }

}