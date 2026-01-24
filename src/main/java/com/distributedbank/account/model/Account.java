package com.distributedbank.account.model;

import com.distributedbank.common.BaseEntity;
import java.math.BigDecimal;

public abstract class Account extends BaseEntity {

    private Customer customer; // Added to store customer information
    private BigDecimal balance;
    private String state; // Active, Frozen, Closed

    public Account(Customer customer, BigDecimal balance, String state) {
        super(); // Calls the constructor of BaseEntity
        this.customer = customer;
        this.balance = balance;
        this.state = state;
    }

    // Getters and setters
    public Customer getCustomer() {
        return customer;
    }

    public void setCustomer(Customer customer) {
        this.customer = customer;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public void setBalance(BigDecimal balance) {
        this.balance = balance;
    }

    public String getState() {
        return state;
    }

    public void setState(String state) {
        this.state = state;
    }

    // Abstract method for withdrawing money
    public abstract void withdraw(BigDecimal amount);

    // Abstract method for depositing money
    public abstract void deposit(BigDecimal amount);
}
