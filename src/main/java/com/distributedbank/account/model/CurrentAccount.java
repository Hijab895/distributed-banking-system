package com.distributedbank.account.model;

import java.math.BigDecimal;

public class CurrentAccount extends Account {

    private BigDecimal overdraftLimit;

    public CurrentAccount(Customer customer, BigDecimal balance, String state, BigDecimal overdraftLimit) {
        super(customer, balance, state); // Pass the customer and other data to Account constructor
        this.overdraftLimit = overdraftLimit;
    }

    public BigDecimal getOverdraftLimit() {
        return overdraftLimit;
    }

    public void setOverdraftLimit(BigDecimal overdraftLimit) {
        this.overdraftLimit = overdraftLimit;
    }

    @Override
    public void withdraw(BigDecimal amount) {
        if (getBalance().add(overdraftLimit).compareTo(amount) < 0) {
            throw new IllegalArgumentException("Insufficient funds, including overdraft");
        }
        setBalance(getBalance().subtract(amount));
    }

    @Override
    public void deposit(BigDecimal amount) {
        setBalance(getBalance().add(amount));
    }
}
