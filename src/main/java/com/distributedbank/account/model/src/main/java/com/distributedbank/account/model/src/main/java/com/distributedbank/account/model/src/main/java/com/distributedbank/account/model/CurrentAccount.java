package com.distributedbank.account.model;

import com.distributedbank.common.Money;
import java.util.Date;

public class CurrentAccount extends Account {
    private Money overdraftLimit;

    public CurrentAccount(String id, Money balance, AccountState state, Date createdAt, Money overdraftLimit) {
        super(id, balance, state, createdAt);
        this.overdraftLimit = overdraftLimit;
    }

    public Money getOverdraftLimit() {
        return overdraftLimit;
    }

    public void setOverdraftLimit(Money overdraftLimit) {
        this.overdraftLimit = overdraftLimit;
    }

    @Override
    public void withdraw(Money amount) {
        if (getState() != AccountState.ACTIVE) {
            throw new IllegalStateException("Account is not active");
        }
        
        double availableBalance = getBalance().getAmount() + overdraftLimit.getAmount();
        if (availableBalance < amount.getAmount()) {
            throw new IllegalArgumentException("Insufficient balance including overdraft limit");
        }
        
        Money newBalance = getBalance().subtract(amount);
        deposit(new Money(0, amount.getCurrency()));
        super.withdraw(getBalance());
        super.deposit(newBalance);
    }

    @Override
    public double calculateInterest() {
        return 0.0;
    }
}
