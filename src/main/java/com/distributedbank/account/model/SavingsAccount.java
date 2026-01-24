package com.distributedbank.account.model;

import java.math.BigDecimal;

public class SavingsAccount extends Account {

    private BigDecimal interestRate;

    public SavingsAccount(Customer customer, BigDecimal balance, String state, BigDecimal interestRate) {
        super(customer, balance, state); // Pass the customer and other data to Account constructor
        this.interestRate = interestRate;
    }

    public BigDecimal getInterestRate() {
        return interestRate;
    }

    public void setInterestRate(BigDecimal interestRate) {
        this.interestRate = interestRate;
    }

    @Override
    public void withdraw(BigDecimal amount) {
        if (getBalance().compareTo(amount) < 0) {
            throw new IllegalArgumentException("Insufficient funds");
        }
        setBalance(getBalance().subtract(amount));
    }

    @Override
    public void deposit(BigDecimal amount) {
        setBalance(getBalance().add(amount));
    }
}
