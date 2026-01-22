package com.distributedbank.account.model;

import com.distributedbank.common.Money;
import java.util.Date;

public abstract class Account {
    private String id;
    private Money balance;
    private AccountState state;
    private Date createdAt;

    public Account(String id, Money balance, AccountState state, Date createdAt) {
        this.id = id;
        this.balance = balance;
        this.state = state;
        this.createdAt = createdAt;
    }

    public String getId() {
        return id;
    }

    public Money getBalance() {
        return balance;
    }

    public AccountState getState() {
        return state;
    }

    public Date getCreatedAt() {
        return createdAt;
    }

    public void deposit(Money amount) {
        if (state != AccountState.ACTIVE) {
            throw new IllegalStateException("Account is not active");
        }
        this.balance = this.balance.add(amount);
    }

    public void withdraw(Money amount) {
        if (state != AccountState.ACTIVE) {
            throw new IllegalStateException("Account is not active");
        }
        if (this.balance.getAmount() < amount.getAmount()) {
            throw new IllegalArgumentException("Insufficient balance");
        }
        this.balance = this.balance.subtract(amount);
    }

    public void freeze() {
        this.state = AccountState.FROZEN;
    }

    public void close() {
        this.state = AccountState.CLOSED;
    }

    public abstract double calculateInterest();
}
