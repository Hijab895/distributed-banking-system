package com.distributedbank.account.model;

import com.distributedbank.common.Money;
import java.util.Date;

public class SavingsAccount extends Account {
    private double interestRate;

    public SavingsAccount(String id, Money balance, AccountState state, Date createdAt, double interestRate) {
        super(id, balance, state, createdAt);
        this.interestRate = interestRate;
    }

    public double getInterestRate() {
        return interestRate;
    }

    public void setInterestRate(double interestRate) {
        this.interestRate = interestRate;
    }

    @Override
    public double calculateInterest() {
        return getBalance().getAmount() * interestRate;
    }
}
