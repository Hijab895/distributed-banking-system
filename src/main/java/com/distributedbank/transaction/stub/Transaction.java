package com.distributedbank.transaction.stub;

import com.distributedbank.common.BaseEntity;
import com.distributedbank.common.Money;

public class Transaction extends BaseEntity {

    private final Money amount;

    public Transaction(Money amount) {
        super();
        this.amount = amount;
    }

    public Money getAmount() {
        return amount;
    }

    public void execute() {
        // stub: no real transaction logic
    }
}

