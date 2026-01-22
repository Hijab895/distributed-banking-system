package com.distributedbank.bank.model;
import com.distributedbank.common.BaseEntity;
import com.distributedbank.transaction.stub.Transaction;

import java.util.ArrayList;
import java.util.List;

public class Bank extends BaseEntity {
    private final String bankId;
    private final String name;
    private final List<Branch> branches;

    public Bank(String bankId, String name) {// constructor
        super();
        this.bankId = bankId;
        this.name = name;
        this.branches = new ArrayList<>();
    }

    public String getBankId() {//getter
        return bankId;
    }

    public String getName() {//getter
        return name;
    }

    public Branch getBranchById(String branchId) {// search branch by id
        return branches.stream()
                .filter(branch -> branch.getBranchId().equals(branchId))
                .findFirst()
                .orElse(null);
    }
    public void createBranch(Branch branch) {//add branch to branch list.
        if (branch == null) {
            throw new IllegalArgumentException("Branch cannot be null");
        }
        this.branches.add(branch);
        touch();
    }
    public void initiateTransaction(Transaction transaction) {// initiate transaction
        if (transaction == null) {
            throw new IllegalArgumentException("Transaction cannot be null");
        }
        transaction.execute();
        touch();
    }
    
}
