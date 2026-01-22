package com.distributedbank.bank.model;
import com.distributedbank.common.BaseEntity;
import com.distributedbank.account.stub.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Branch extends BaseEntity{ // constructors
    private final String branchId;
    private final List<Account> accounts;
    public Branch(String branchId) {
        super();
        this.branchId = branchId;
        this.accounts = new ArrayList<>();
    }
public String getBranchId() {// used by bank to find branches
    return branchId;
    }
public List<Account> getAllAccounts() {// return read only list of all accounts
    return Collections.unmodifiableList(accounts);
    }
public void addAccount(Account account) {// add account to branch
        if (account == null) {
            throw new IllegalArgumentException("Account cannot be null");
        }
        this.accounts.add(account);
        touch();
    }
public Account getAccountById(String accountId) {// search account by id
    return accounts.stream()
            .filter(account -> account.getId().equals(accountId))
            .findFirst()
            .orElse(null);
    }
}
