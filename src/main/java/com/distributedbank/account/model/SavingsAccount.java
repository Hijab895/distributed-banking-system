package com.distributedbank.account.model;

import com.distributedbank.common.Money;

public class SavingsAccount extends Account {
    private double interestRate;

    public SavingsAccount(Money balance, AccountState state, double interestRate) {
        super(balance, state);
        if (interestRate < 0) {
            throw new IllegalArgumentException("Interest rate cannot be negative");
        }
        this.interestRate = interestRate;
    }

    public double getInterestRate() {
        return interestRate;
    }

    public void setInterestRate(double interestRate) {
        if (interestRate < 0) {
            throw new IllegalArgumentException("Interest rate cannot be negative");
        }
        this.interestRate = interestRate;
        touch();
    }

    @Override
    public double calculateInterest() {
        return getBalance().getAmount().doubleValue() * interestRate;
    }
}
