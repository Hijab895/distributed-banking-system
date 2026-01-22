package com.distributedbank.transaction.model;

import com.distributedbank.concurrency.LockManager;
import com.distributedbank.common.Money;
import com.distributedbank.account.model.Account;
import com.distributedbank.failure.FailureSimulator;

public class InterBankTransaction extends Transaction {
    private String destinationBankId; // For simulation

    public InterBankTransaction(Money amount, Account source, Account destination, String destBankId) {
        super(amount, source, destination);
        this.destinationBankId = destBankId;
    }

    public String getDestinationBankId() { return destinationBankId; }

    @Override
    public void execute() throws Exception {
        if (!isValid()) throw new Exception("Invalid transaction");

        setState(TransactionState.PENDING);
         LockManager.acquireLock(sourceAccount.getId());

        try {
            sourceAccount.withdraw(getAmount());
            if (sendToRemoteBank()) {
                if (receiveConfirmation()) {
                    destinationAccount.deposit(getAmount());
                    setState(TransactionState.COMPLETED);
                } else {
                    throw new Exception("Remote confirmation failed");
                }
            } else {
                throw new Exception("Remote send failed");
            }
        } catch (Exception e) {
            rollback();
            fail(e.getMessage());
            FailureSimulator.simulateNetworkFailure();
            throw e;
        } finally {
             LockManager.releaseLock(sourceAccount.getId());
        }
    }

    private boolean sendToRemoteBank() {
        return true;
    }

    private boolean receiveConfirmation() {
        return Math.random() > 0.2;
    }

    @Override
    public void rollback() {
        super.rollback();
        sourceAccount.deposit(getAmount());
        destinationAccount.withdraw(getAmount());
    }

    @Override
    public boolean isValid() {
        return super.isValid()
                && !sourceAccount.getId().equals(destinationAccount.getId())
                && sourceAccount.getBalance().compareTo(getAmount()) >= 0;
    }

}