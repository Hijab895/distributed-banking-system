package com.distributedbank.account.model;

import com.distributedbank.common.Money;

public class CurrentAccount extends Account {
    private Money overdraftLimit;

    public CurrentAccount(Money balance, AccountState state, Money overdraftLimit) {
        super(balance, state);
        if (overdraftLimit == null) throw new IllegalArgumentException("Overdraft limit cannot be null");
        if (overdraftLimit.getAmount().compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Overdraft limit cannot be negative");
        }
        if (balance.getCurrency() != null && overdraftLimit.getCurrency() != null
                && !balance.getCurrency().equals(overdraftLimit.getCurrency())) {
            throw new IllegalArgumentException("Currency mismatch between balance and overdraft limit");
        }
        this.overdraftLimit = overdraftLimit;
    }

    public Money getOverdraftLimit() {
        return overdraftLimit;
    }

    public void setOverdraftLimit(Money overdraftLimit) {
        if (overdraftLimit == null) throw new IllegalArgumentException("Overdraft limit cannot be null");
        if (overdraftLimit.getAmount().compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Overdraft limit cannot be negative");
        }
        if (balance.getCurrency() != null && overdraftLimit.getCurrency() != null
                && !balance.getCurrency().equals(overdraftLimit.getCurrency())) {
            throw new IllegalArgumentException("Currency mismatch between balance and overdraft limit");
        }
        this.overdraftLimit = overdraftLimit;
        touch();
    }

    @Override
    public void withdraw(Money amount) {
        ensureActive();
        validateAmount(amount);
        ensureSameCurrency(balance, amount);

        // Available balance is balance + overdraft limit
        double available = balance.getAmount().add(overdraftLimit.getAmount()).doubleValue();
        if (available < amount.getAmount().doubleValue()) {
            throw new IllegalArgumentException("Insufficient balance including overdraft limit");
        }

        // Subtract from balance, potentially going negative
        this.balance = this.balance.subtract(amount);
        touch();
    }

    @Override
    public double calculateInterest() {
        return 0.0;
    }
}
