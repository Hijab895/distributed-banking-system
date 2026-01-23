package com.distributedbank.account.model;

import com.distributedbank.common.BaseEntity;
import com.distributedbank.common.Money;

public abstract class Account extends BaseEntity {
    protected Money balance;
    protected AccountState state;

    public Account(Money balance, AccountState state) {
        super();  // Initializes id, createdAt, updatedAt from BaseEntity
        if (balance == null) throw new IllegalArgumentException("Balance cannot be null");
        if (state == null) throw new IllegalArgumentException("State cannot be null");

        // Ensure the initial balance is non-negative
        if (balance.getAmount().compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Initial balance cannot be negative");
        }

        this.balance = balance;
        this.state = state;
    }

    public Money getBalance() {
        return balance;
    }

    public AccountState getState() {
        return state;
    }

    public void deposit(Money amount) {
        ensureActive();
        validateAmount(amount);
        ensureSameCurrency(balance, amount);

        this.balance = this.balance.add(amount);
        touch();
    }

    public void withdraw(Money amount) {
        ensureActive();
        validateAmount(amount);
        ensureSameCurrency(balance, amount);

        if (this.balance.getAmount().compareTo(amount.getAmount()) < 0) {
            throw new IllegalArgumentException("Insufficient balance");
        }

        this.balance = this.balance.subtract(amount);
        touch();
    }

    public void freeze() {
        this.state = AccountState.FROZEN;
        touch();
    }

    public void close() {
        this.state = AccountState.CLOSED;
        touch();
    }

    public abstract double calculateInterest();

    // Helper Methods
    protected void ensureActive() {
        if (state != AccountState.ACTIVE) {
            throw new IllegalStateException("Account is not active");
        }
    }

    protected void validateAmount(Money amount) {
        if (amount == null) throw new IllegalArgumentException("Amount cannot be null");
        if (amount.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Amount must be positive");
        }
    }

    protected void ensureSameCurrency(Money a, Money b) {
        if (a.getCurrency() == null || b.getCurrency() == null) return;
        if (!a.getCurrency().equals(b.getCurrency())) {
            throw new IllegalArgumentException("Currency mismatch");
        }
    }
}
