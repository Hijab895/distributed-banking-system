package com.distributedbank.account.stub;

import com.distributedbank.common.BaseEntity;
import com.distributedbank.common.Money;

public class Account extends BaseEntity {

    private Money balance;

    public Account(Money initialBalance) {
        super();
        this.balance = initialBalance;
    }

    public Money getBalance() {
        return balance;
    }

    public void deposit(Money amount) {
        // stub logic (minimal)
        this.balance = this.balance.add(amount);
        touch();
    }

    public void withdraw(Money amount) {
        // stub logic (NO validation)
        this.balance = this.balance.subtract(amount);
        touch();
    }
}

