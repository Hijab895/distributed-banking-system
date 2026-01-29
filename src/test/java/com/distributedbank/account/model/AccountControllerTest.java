package com.distributedbank.account;

import com.distributedbank.account.controller.AccountController;
import com.distributedbank.account.dao.AccountDAO;
import com.distributedbank.account.dao.CustomerDAO;
import com.distributedbank.account.model.*;
import com.distributedbank.common.Money;
import com.distributedbank.audit.service.AuditService;

import java.math.BigDecimal;

/**
 * Test class for AccountController
 * Tests all business logic, validations, and edge cases
 */
public class AccountControllerTest {

    public static void main(String[] args) {
        System.out.println("=== TESTING ACCOUNT CONTROLLER ===\n");

        // Setup DAOs
        CustomerDAO customerDAO = new CustomerDAO();
        AccountDAO accountDAO = new AccountDAO(customerDAO);
        AccountController controller = new AccountController(accountDAO, customerDAO);

        // Run all tests
        test1_CreateSavingsAccount(controller, customerDAO);
        test2_CreateCurrentAccount(controller, customerDAO);
        test3_DepositWithValidation(controller, customerDAO);
        test4_WithdrawWithValidation(controller, customerDAO);
        test5_DepositExceedsMaximum(controller, customerDAO);
        test6_WithdrawExceedsMaximum(controller, customerDAO);
        test7_WithdrawInsufficientFunds(controller, customerDAO);
        test8_FreezeAccount(controller, customerDAO);
        test9_UnfreezeAccount(controller, customerDAO);
        test10_CloseAccount(controller, customerDAO);
        test11_CannotDepositToClosedAccount(controller, customerDAO);
        test12_CannotWithdrawFromFrozenAccount(controller, customerDAO);
        test13_CalculateAndApplyInterest(controller, customerDAO);
        test14_UpdateInterestRate(controller, customerDAO);
        test15_UpdateOverdraftLimit(controller, customerDAO);
        test16_GetBalance(controller, customerDAO);
        test17_GetAvailableBalance(controller, customerDAO);
        test18_ValidateAccountOwnership(controller, customerDAO);
        test19_CanDeleteAccount(controller, customerDAO);
        test20_CurrencyMismatch(controller, customerDAO);
        test21_NegativeInitialDeposit(controller, customerDAO);
        test22_InvalidAccountType(controller, customerDAO);
        test23_CreateAccountForNonExistentCustomer(controller);

        System.out.println("\n=== ALL ACCOUNT CONTROLLER TESTS COMPLETED ===");
    }

    private static void test1_CreateSavingsAccount(AccountController controller, CustomerDAO customerDAO) {
        System.out.println("--- Test 1: Create Savings Account ---");
        try {
            Customer customer = new Customer("Alice Johnson", "alice@test.com", "pass123");
            customerDAO.save(customer);

            Account account = controller.createAccount(
                    customer.getId(),
                    "SAVINGS",
                    null,
                    new BigDecimal("1000.00")
            );

            System.out.println("✓ Savings account created!");
            System.out.println("  Account ID: " + account.getId());
            System.out.println("  Type: " + (account instanceof SavingsAccount ? "SAVINGS" : "OTHER"));
            System.out.println("  Balance: " + account.getBalance().getAmount());
            System.out.println("  State: " + account.getState());
        } catch (Exception e) {
            System.out.println("✗ Test failed: " + e.getMessage());
            e.printStackTrace();
        }
        System.out.println();
    }

    private static void test2_CreateCurrentAccount(AccountController controller, CustomerDAO customerDAO) {
        System.out.println("--- Test 2: Create Current Account ---");
        try {
            Customer customer = new Customer("Bob Smith", "bob@test.com", "pass456");
            customerDAO.save(customer);

            Account account = controller.createAccount(
                    customer.getId(),
                    "CURRENT",
                    null,
                    new BigDecimal("500.00")
            );

            System.out.println("✓ Current account created!");
            System.out.println("  Account ID: " + account.getId());
            System.out.println("  Type: " + (account instanceof CurrentAccount ? "CURRENT" : "OTHER"));
            System.out.println("  Balance: " + account.getBalance().getAmount());
            System.out.println("  Overdraft: " + ((CurrentAccount)account).getOverdraftLimit().getAmount());
        } catch (Exception e) {
            System.out.println("✗ Test failed: " + e.getMessage());
            e.printStackTrace();
        }
        System.out.println();
    }

    private static void test3_DepositWithValidation(AccountController controller, CustomerDAO customerDAO) {
        System.out.println("--- Test 3: Deposit with Validation ---");
        try {
            Customer customer = new Customer("Carol White", "carol@test.com", "pass789");
            customerDAO.save(customer);

            Account account = controller.createAccount(
                    customer.getId(),
                    "SAVINGS",
                    null,
                    new BigDecimal("100.00")
            );

            System.out.println("Initial balance: " + account.getBalance().getAmount());

            controller.deposit(account.getId(), new BigDecimal("500.00"), "USD");

            Money newBalance = controller.getBalance(account.getId());
            System.out.println("✓ Deposit successful!");
            System.out.println("  New balance: " + newBalance.getAmount());
            System.out.println("  Expected: 600.00");
            System.out.println("  Match? " + (newBalance.getAmount().compareTo(new BigDecimal("600.00")) == 0));
        } catch (Exception e) {
            System.out.println("✗ Test failed: " + e.getMessage());
            e.printStackTrace();
        }
        System.out.println();
    }

    private static void test4_WithdrawWithValidation(AccountController controller, CustomerDAO customerDAO) {
        System.out.println("--- Test 4: Withdraw with Validation ---");
        try {
            Customer customer = new Customer("Dave Brown", "dave@test.com", "pass101");
            customerDAO.save(customer);

            Account account = controller.createAccount(
                    customer.getId(),
                    "SAVINGS",
                    null,
                    new BigDecimal("1000.00")
            );

            controller.withdraw(account.getId(), new BigDecimal("300.00"), "USD");

            Money newBalance = controller.getBalance(account.getId());
            System.out.println("✓ Withdrawal successful!");
            System.out.println("  New balance: " + newBalance.getAmount());
            System.out.println("  Expected: 700.00");
            System.out.println("  Match? " + (newBalance.getAmount().compareTo(new BigDecimal("700.00")) == 0));
        } catch (Exception e) {
            System.out.println("✗ Test failed: " + e.getMessage());
            e.printStackTrace();
        }
        System.out.println();
    }

    private static void test5_DepositExceedsMaximum(AccountController controller, CustomerDAO customerDAO) {
        System.out.println("--- Test 5: Deposit Exceeds Maximum (Should Fail) ---");
        try {
            Customer customer = new Customer("Eve Green", "eve@test.com", "pass202");
            customerDAO.save(customer);

            Account account = controller.createAccount(
                    customer.getId(),
                    "SAVINGS",
                    null,
                    new BigDecimal("100.00")
            );

            controller.deposit(account.getId(), new BigDecimal("60000.00"), "USD");
            System.out.println("✗ Should have thrown exception!");
        } catch (IllegalArgumentException e) {
            System.out.println("✓ Correctly prevented excessive deposit: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("✗ Wrong exception: " + e.getMessage());
        }
        System.out.println();
    }

    private static void test6_WithdrawExceedsMaximum(AccountController controller, CustomerDAO customerDAO) {
        System.out.println("--- Test 6: Withdraw Exceeds Maximum (Should Fail) ---");
        try {
            Customer customer = new Customer("Frank Yellow", "frank@test.com", "pass303");
            customerDAO.save(customer);

            Account account = controller.createAccount(
                    customer.getId(),
                    "SAVINGS",
                    null,
                    new BigDecimal("20000.00")
            );

            controller.withdraw(account.getId(), new BigDecimal("15000.00"), "USD");
            System.out.println("✗ Should have thrown exception!");
        } catch (IllegalArgumentException e) {
            System.out.println("✓ Correctly prevented excessive withdrawal: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("✗ Wrong exception: " + e.getMessage());
        }
        System.out.println();
    }

    private static void test7_WithdrawInsufficientFunds(AccountController controller, CustomerDAO customerDAO) {
        System.out.println("--- Test 7: Withdraw Insufficient Funds (Should Fail) ---");
        try {
            Customer customer = new Customer("Grace Blue", "grace@test.com", "pass404");
            customerDAO.save(customer);

            Account account = controller.createAccount(
                    customer.getId(),
                    "SAVINGS",
                    null,
                    new BigDecimal("100.00")
            );

            controller.withdraw(account.getId(), new BigDecimal("200.00"), "USD");
            System.out.println("✗ Should have thrown exception!");
        } catch (IllegalArgumentException e) {
            System.out.println("✓ Correctly prevented overdraft: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("✗ Wrong exception: " + e.getMessage());
        }
        System.out.println();
    }

    private static void test8_FreezeAccount(AccountController controller, CustomerDAO customerDAO) {
        System.out.println("--- Test 8: Freeze Account ---");
        try {
            Customer customer = new Customer("Henry Red", "henry@test.com", "pass505");
            customerDAO.save(customer);

            Account account = controller.createAccount(
                    customer.getId(),
                    "SAVINGS",
                    null,
                    new BigDecimal("1000.00")
            );

            System.out.println("State before freeze: " + account.getState());
            controller.freezeAccount(account.getId());

            Account frozenAccount = controller.getAccount(account.getId());
            System.out.println("✓ Account frozen!");
            System.out.println("  New state: " + frozenAccount.getState());
            System.out.println("  Is FROZEN? " + (frozenAccount.getState() == AccountState.FROZEN));
        } catch (Exception e) {
            System.out.println("✗ Test failed: " + e.getMessage());
            e.printStackTrace();
        }
        System.out.println();
    }

    private static void test9_UnfreezeAccount(AccountController controller, CustomerDAO customerDAO) {
        System.out.println("--- Test 9: Unfreeze Account ---");
        try {
            Customer customer = new Customer("Iris Pink", "iris@test.com", "pass606");
            customerDAO.save(customer);

            Account account = controller.createAccount(
                    customer.getId(),
                    "SAVINGS",
                    null,
                    new BigDecimal("1000.00")
            );

            controller.freezeAccount(account.getId());
            System.out.println("State after freeze: " + controller.getAccount(account.getId()).getState());

            controller.unfreezeAccount(account.getId());
            Account unfrozenAccount = controller.getAccount(account.getId());

            System.out.println("✓ Account unfrozen!");
            System.out.println("  New state: " + unfrozenAccount.getState());
            System.out.println("  Is ACTIVE? " + (unfrozenAccount.getState() == AccountState.ACTIVE));
        } catch (Exception e) {
            System.out.println("✗ Test failed: " + e.getMessage());
            e.printStackTrace();
        }
        System.out.println();
    }

    private static void test10_CloseAccount(AccountController controller, CustomerDAO customerDAO) {
        System.out.println("--- Test 10: Close Account ---");
        try {
            Customer customer = new Customer("Jack Orange", "jack@test.com", "pass707");
            customerDAO.save(customer);

            Account account = controller.createAccount(
                    customer.getId(),
                    "SAVINGS",
                    null,
                    new BigDecimal("0.00")
            );

            controller.closeAccount(account.getId());
            Account closedAccount = controller.getAccount(account.getId());

            System.out.println("✓ Account closed!");
            System.out.println("  New state: " + closedAccount.getState());
            System.out.println("  Is CLOSED? " + (closedAccount.getState() == AccountState.CLOSED));
        } catch (Exception e) {
            System.out.println("✗ Test failed: " + e.getMessage());
            e.printStackTrace();
        }
        System.out.println();
    }

    private static void test11_CannotDepositToClosedAccount(AccountController controller, CustomerDAO customerDAO) {
        System.out.println("--- Test 11: Cannot Deposit to Closed Account (Should Fail) ---");
        try {
            Customer customer = new Customer("Kate Purple", "kate@test.com", "pass808");
            customerDAO.save(customer);

            Account account = controller.createAccount(
                    customer.getId(),
                    "SAVINGS",
                    null,
                    new BigDecimal("0.00")
            );

            controller.closeAccount(account.getId());
            controller.deposit(account.getId(), new BigDecimal("100.00"), "USD");

            System.out.println("✗ Should have thrown exception!");
        } catch (IllegalStateException e) {
            System.out.println("✓ Correctly prevented deposit to closed account: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("✗ Wrong exception: " + e.getMessage());
        }
        System.out.println();
    }

    private static void test12_CannotWithdrawFromFrozenAccount(AccountController controller, CustomerDAO customerDAO) {
        System.out.println("--- Test 12: Cannot Withdraw from Frozen Account (Should Fail) ---");
        try {
            Customer customer = new Customer("Leo Gray", "leo@test.com", "pass909");
            customerDAO.save(customer);

            Account account = controller.createAccount(
                    customer.getId(),
                    "SAVINGS",
                    null,
                    new BigDecimal("1000.00")
            );

            controller.freezeAccount(account.getId());
            controller.withdraw(account.getId(), new BigDecimal("100.00"), "USD");

            System.out.println("✗ Should have thrown exception!");
        } catch (IllegalStateException e) {
            System.out.println("✓ Correctly prevented withdrawal from frozen account: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("✗ Wrong exception: " + e.getMessage());
        }
        System.out.println();
    }

    private static void test13_CalculateAndApplyInterest(AccountController controller, CustomerDAO customerDAO) {
        System.out.println("--- Test 13: Calculate and Apply Interest ---");
        try {
            Customer customer = new Customer("Mia Silver", "mia@test.com", "pass010");
            customerDAO.save(customer);

            Account account = controller.createAccount(
                    customer.getId(),
                    "SAVINGS",
                    null,
                    new BigDecimal("1000.00")
            );

            Money interest = controller.calculateAndApplyInterest(account.getId());
            Money newBalance = controller.getBalance(account.getId());

            System.out.println("✓ Interest applied!");
            System.out.println("  Interest amount: " + interest.getAmount());
            System.out.println("  New balance: " + newBalance.getAmount());
            System.out.println("  Balance increased? " + (newBalance.getAmount().compareTo(new BigDecimal("1000.00")) > 0));
        } catch (Exception e) {
            System.out.println("✗ Test failed: " + e.getMessage());
            e.printStackTrace();
        }
        System.out.println();
    }

    private static void test14_UpdateInterestRate(AccountController controller, CustomerDAO customerDAO) {
        System.out.println("--- Test 14: Update Interest Rate ---");
        try {
            Customer customer = new Customer("Nina Gold", "nina@test.com", "pass111");
            customerDAO.save(customer);

            Account account = controller.createAccount(
                    customer.getId(),
                    "SAVINGS",
                    null,
                    new BigDecimal("1000.00")
            );

            controller.updateInterestRate(account.getId(), 0.05);

            System.out.println("✓ Interest rate updated!");
            SavingsAccount savingsAccount = (SavingsAccount) controller.getAccount(account.getId());
            System.out.println("  New rate: " + savingsAccount.getInterestRate());
            System.out.println("  Expected: 0.05");
            System.out.println("  Match? " + (savingsAccount.getInterestRate() == 0.05));
        } catch (Exception e) {
            System.out.println("✗ Test failed: " + e.getMessage());
            e.printStackTrace();
        }
        System.out.println();
    }

    private static void test15_UpdateOverdraftLimit(AccountController controller, CustomerDAO customerDAO) {
        System.out.println("--- Test 15: Update Overdraft Limit ---");
        try {
            Customer customer = new Customer("Oscar Bronze", "oscar@test.com", "pass222");
            customerDAO.save(customer);

            Account account = controller.createAccount(
                    customer.getId(),
                    "CURRENT",
                    null,
                    new BigDecimal("500.00")
            );

            controller.updateOverdraftLimit(account.getId(), new BigDecimal("2000.00"));

            System.out.println("✓ Overdraft limit updated!");
            CurrentAccount currentAccount = (CurrentAccount) controller.getAccount(account.getId());
            System.out.println("  New limit: " + currentAccount.getOverdraftLimit().getAmount());
            System.out.println("  Expected: 2000.00");
            System.out.println("  Match? " + (currentAccount.getOverdraftLimit().getAmount().compareTo(new BigDecimal("2000.00")) == 0));
        } catch (Exception e) {
            System.out.println("✗ Test failed: " + e.getMessage());
            e.printStackTrace();
        }
        System.out.println();
    }

    private static void test16_GetBalance(AccountController controller, CustomerDAO customerDAO) {
        System.out.println("--- Test 16: Get Balance ---");
        try {
            Customer customer = new Customer("Paula Copper", "paula@test.com", "pass333");
            customerDAO.save(customer);

            Account account = controller.createAccount(
                    customer.getId(),
                    "SAVINGS",
                    null,
                    new BigDecimal("750.00")
            );

            Money balance = controller.getBalance(account.getId());

            System.out.println("✓ Balance retrieved!");
            System.out.println("  Balance: " + balance.getAmount());
            System.out.println("  Expected: 750.00");
            System.out.println("  Match? " + (balance.getAmount().compareTo(new BigDecimal("750.00")) == 0));
        } catch (Exception e) {
            System.out.println("✗ Test failed: " + e.getMessage());
            e.printStackTrace();
        }
        System.out.println();
    }

    private static void test17_GetAvailableBalance(AccountController controller, CustomerDAO customerDAO) {
        System.out.println("--- Test 17: Get Available Balance (Current Account) ---");
        try {
            Customer customer = new Customer("Quinn Platinum", "quinn@test.com", "pass444");
            customerDAO.save(customer);

            Account account = controller.createAccount(
                    customer.getId(),
                    "CURRENT",
                    null,
                    new BigDecimal("500.00")
            );

            Money availableBalance = controller.getAvailableBalance(account.getId());

            System.out.println("✓ Available balance retrieved!");
            System.out.println("  Available balance: " + availableBalance.getAmount());
            System.out.println("  Expected: 1500.00 (500 + 1000 overdraft)");
            System.out.println("  Match? " + (availableBalance.getAmount().compareTo(new BigDecimal("1500.00")) == 0));
        } catch (Exception e) {
            System.out.println("✗ Test failed: " + e.getMessage());
            e.printStackTrace();
        }
        System.out.println();
    }

    private static void test18_ValidateAccountOwnership(AccountController controller, CustomerDAO customerDAO) {
        System.out.println("--- Test 18: Validate Account Ownership ---");
        try {
            Customer customer = new Customer("Rachel Diamond", "rachel@test.com", "pass555");
            customerDAO.save(customer);

            Account account = controller.createAccount(
                    customer.getId(),
                    "SAVINGS",
                    null,
                    new BigDecimal("1000.00")
            );

            boolean isOwner = controller.validateAccountOwnership(account.getId(), customer.getId());
            boolean isNotOwner = controller.validateAccountOwnership(account.getId(), "fake-customer-id");

            System.out.println("✓ Ownership validation working!");
            System.out.println("  Correct customer is owner? " + isOwner);
            System.out.println("  Fake customer is not owner? " + !isNotOwner);
        } catch (Exception e) {
            System.out.println("✗ Test failed: " + e.getMessage());
            e.printStackTrace();
        }
        System.out.println();
    }

    private static void test19_CanDeleteAccount(AccountController controller, CustomerDAO customerDAO) {
        System.out.println("--- Test 19: Can Delete Account ---");
        try {
            Customer customer = new Customer("Sam Emerald", "sam@test.com", "pass666");
            customerDAO.save(customer);

            Account account = controller.createAccount(
                    customer.getId(),
                    "SAVINGS",
                    null,
                    new BigDecimal("0.00")
            );

            boolean canDeleteBefore = controller.canDeleteAccount(account.getId());
            controller.closeAccount(account.getId());
            boolean canDeleteAfter = controller.canDeleteAccount(account.getId());

            System.out.println("✓ Delete eligibility checked!");
            System.out.println("  Can delete before close? " + canDeleteBefore);
            System.out.println("  Can delete after close? " + canDeleteAfter);
        } catch (Exception e) {
            System.out.println("✗ Test failed: " + e.getMessage());
            e.printStackTrace();
        }
        System.out.println();
    }

    private static void test20_CurrencyMismatch(AccountController controller, CustomerDAO customerDAO) {
        System.out.println("--- Test 20: Currency Mismatch (Should Fail) ---");
        try {
            Customer customer = new Customer("Tina Ruby", "tina@test.com", "pass777");
            customerDAO.save(customer);

            Account account = controller.createAccount(
                    customer.getId(),
                    "SAVINGS",
                    null,
                    new BigDecimal("1000.00")
            );

            controller.deposit(account.getId(), new BigDecimal("100.00"), "EUR");
            System.out.println("✗ Should have thrown exception!");
        } catch (IllegalArgumentException e) {
            System.out.println("✓ Correctly prevented currency mismatch: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("✗ Wrong exception: " + e.getMessage());
        }
        System.out.println();
    }

    private static void test21_NegativeInitialDeposit(AccountController controller, CustomerDAO customerDAO) {
        System.out.println("--- Test 21: Negative Initial Deposit (Should Fail) ---");
        try {
            Customer customer = new Customer("Uma Sapphire", "uma@test.com", "pass888");
            customerDAO.save(customer);

            controller.createAccount(
                    customer.getId(),
                    "SAVINGS",
                    null,
                    new BigDecimal("-100.00")
            );
            System.out.println("✗ Should have thrown exception!");
        } catch (IllegalArgumentException e) {
            System.out.println("✓ Correctly prevented negative deposit: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("✗ Wrong exception: " + e.getMessage());
        }
        System.out.println();
    }

    private static void test22_InvalidAccountType(AccountController controller, CustomerDAO customerDAO) {
        System.out.println("--- Test 22: Invalid Account Type (Should Fail) ---");
        try {
            Customer customer = new Customer("Victor Pearl", "victor@test.com", "pass999");
            customerDAO.save(customer);

            controller.createAccount(
                    customer.getId(),
                    "CHECKING",
                    null,
                    new BigDecimal("100.00")
            );
            System.out.println("✗ Should have thrown exception!");
        } catch (IllegalArgumentException e) {
            System.out.println("✓ Correctly rejected invalid account type: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("✗ Wrong exception: " + e.getMessage());
        }
        System.out.println();
    }

    private static void test23_CreateAccountForNonExistentCustomer(AccountController controller) {
        System.out.println("--- Test 23: Create Account for Non-existent Customer (Should Fail) ---");
        try {
            controller.createAccount(
                    "non-existent-customer-id",
                    "SAVINGS",
                    null,
                    new BigDecimal("100.00")
            );
            System.out.println("✗ Should have thrown exception!");
        } catch (IllegalArgumentException e) {
            System.out.println("✓ Correctly rejected non-existent customer: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("✗ Wrong exception: " + e.getMessage());
        }
        System.out.println();
    }
}
