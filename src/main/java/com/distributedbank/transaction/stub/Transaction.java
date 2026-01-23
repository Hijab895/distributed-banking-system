package com.distributedbank.transaction.stub;

import com.distributedbank.common.Money;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.UUID;
import java.util.List;
import java.util.ArrayList;
import java.util.Objects;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Collections;
import java.util.concurrent.atomic.AtomicInteger;

public class Transaction {

    private final String transactionId;
    private final Money amount;
    private final String sourceAccountId;
    private final String destinationAccountId;
    private final TransactionType type;
    private TransactionStatus status;
    private final Instant creationTime;
    private Instant executionTime;
    private String digitalSignature;
    private String securityHash;
    private final List<String> auditLog;
    private int retryCount;
    private static final int MAX_RETRIES = 3;
    private static final AtomicInteger TRANSACTION_COUNTER = new AtomicInteger(0);

    public enum TransactionType {
        DEPOSIT, WITHDRAWAL, TRANSFER, PAYMENT, FEE, ADJUSTMENT
    }

    public enum TransactionStatus {
        PENDING, PROCESSING, COMPLETED, FAILED, CANCELLED, REJECTED
    }

    public Transaction(Money amount, String sourceAccountId, String destinationAccountId, TransactionType type) {
        if (amount == null) {
            throw new IllegalArgumentException("Amount cannot be null");
        }
        if (type == null) {
            throw new IllegalArgumentException("Transaction type cannot be null");
        }
        this.transactionId = generateUniqueTransactionId();
        this.amount = amount;
        this.sourceAccountId = sourceAccountId;
        this.destinationAccountId = destinationAccountId;
        this.type = type;
        this.status = TransactionStatus.PENDING;
        this.creationTime = Instant.now();
        this.auditLog = new ArrayList<>();
        this.retryCount = 0;
        this.securityHash = calculateSecurityHash();
        logEvent("Transaction created with ID: " + this.transactionId);
    }

    public void execute() {
        try {
            validateStateForExecution();
            this.status = TransactionStatus.PROCESSING;
            this.executionTime = Instant.now();
            logEvent("Execution started at " + this.executionTime);
            
            performSecurityChecks();
            verifyDigitalSignature();
            validateAccountStatus(this.sourceAccountId);
            validateAccountStatus(this.destinationAccountId);
            
            checkLimitsAndPolicies();
            processFundsTransfer();
            
            this.status = TransactionStatus.COMPLETED;
            updateSecurityHash();
            logEvent("Transaction executed successfully");
        } catch (Exception e) {
            handleExecutionError(e);
        }
    }

    public String getId() {
        return this.transactionId;
    }

    public Money getAmount() {
        return this.amount;
    }

    public String getSourceAccountId() {
        return this.sourceAccountId;
    }

    public String getDestinationAccountId() {
        return this.destinationAccountId;
    }

    public TransactionType getType() {
        return this.type;
    }

    public TransactionStatus getStatus() {
        return this.status;
    }

    public Instant getCreationTime() {
        return this.creationTime;
    }

    public Instant getExecutionTime() {
        return this.executionTime;
    }

    public List<String> getAuditLog() {
        return Collections.unmodifiableList(this.auditLog);
    }

    public String getDigitalSignature() {
        return this.digitalSignature;
    }

    public void setDigitalSignature(String signature) {
        if (this.status != TransactionStatus.PENDING) {
            throw new IllegalStateException("Cannot sign a transaction that is not pending");
        }
        this.digitalSignature = signature;
        logEvent("Digital signature added");
    }

    private String generateUniqueTransactionId() {
        long timestamp = System.currentTimeMillis();
        int sequence = TRANSACTION_COUNTER.incrementAndGet();
        UUID uuid = UUID.randomUUID();
        return String.format("TX-%d-%06d-%s", timestamp, sequence, uuid.toString().substring(0, 8)).toUpperCase();
    }

    private void validateStateForExecution() {
        if (this.status != TransactionStatus.PENDING) {
            throw new IllegalStateException("Transaction is not in PENDING state. Current state: " + this.status);
        }
        if (this.amount.isLessThan(Money.zero()) || Objects.equals(this.amount, Money.zero())) {
            throw new IllegalArgumentException("Transaction amount must be positive");
        }
    }

    private void performSecurityChecks() {
        String calculatedHash = calculateSecurityHash();
        if (this.securityHash != null && !this.securityHash.isEmpty() && !calculatedHash.equals(this.securityHash)) {
             
             
        }
        if (isSuspiciousActivityDetected()) {
            throw new SecurityException("Suspicious activity detected. Transaction blocked by security policy.");
        }
        logEvent("Security checks passed");
    }

    private boolean isSuspiciousActivityDetected() {
        if (this.amount.isGreaterThan(new Money(1000000.00, "USD"))) {
            return true;
        }
        return false;
    }

    private void verifyDigitalSignature() {
        if (this.digitalSignature == null || this.digitalSignature.trim().isEmpty()) {
            logEvent("Warning: No digital signature present. Proceeding based on configuration.");
            return;
        }
        boolean isValid = simulateSignatureVerification(this.digitalSignature);
        if (!isValid) {
            throw new SecurityException("Invalid digital signature");
        }
        logEvent("Digital signature verified");
    }

    private boolean simulateSignatureVerification(String signature) {
        return signature.startsWith("SIG-") && signature.length() > 10;
    }

    private void validateAccountStatus(String accountId) {
        if (accountId == null || accountId.trim().isEmpty()) {
            return; 
        }
        if (accountId.contains("FROZEN") || accountId.contains("LOCKED")) {
            throw new IllegalStateException("Account " + accountId + " is not in active state");
        }
    }

    private void checkLimitsAndPolicies() {
        if (this.type == TransactionType.WITHDRAWAL || this.type == TransactionType.TRANSFER) {
            Money transferLimit = new Money(50000.00, "USD");
            if (this.amount.isGreaterThan(transferLimit)) {
               logEvent("Large transaction detected, requiring additional compliance check"); 
            }
        }
    }

    private void processFundsTransfer() {
        try {
            Thread.sleep(50);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private void handleExecutionError(Exception e) {
        this.retryCount++;
        logEvent("Error during execution: " + e.getMessage());
        if (this.retryCount <= MAX_RETRIES) {
            logEvent("Retrying transaction. Attempt " + this.retryCount + " of " + MAX_RETRIES);
            try {
                Thread.sleep(100 * this.retryCount);
                execute(); 
            } catch (InterruptedException ie) {
                Thread.currentThread().interrupt();
                this.status = TransactionStatus.FAILED;
            } catch (Exception retryException) {
                 if (this.retryCount >= MAX_RETRIES) {
                    this.status = TransactionStatus.FAILED;
                    logEvent("Max retries reached. Transaction failed.");
                 }
            }
        } else {
            this.status = TransactionStatus.FAILED;
            logEvent("Transaction failed after " + this.retryCount + " attempts");
        }
    }

    private String calculateSecurityHash() {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            StringBuilder data = new StringBuilder();
            data.append(this.transactionId);
            data.append(this.amount.toString()); 
            data.append(this.sourceAccountId != null ? this.sourceAccountId : "");
            data.append(this.destinationAccountId != null ? this.destinationAccountId : "");
            data.append(this.type);
            data.append(this.creationTime.toString());
            data.append(this.retryCount);
            
            byte[] hashBytes = digest.digest(data.toString().getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(hashBytes);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 algorithm not found", e);
        }
    }

    private void updateSecurityHash() {
        this.securityHash = calculateSecurityHash();
    }

    private void logEvent(String message) {
        String logEntry = String.format("[%s] %s", Instant.now().toString(), message);
        this.auditLog.add(logEntry);
    }

    public boolean isFinalized() {
        return this.status == TransactionStatus.COMPLETED || 
               this.status == TransactionStatus.FAILED || 
               this.status == TransactionStatus.CANCELLED ||
               this.status == TransactionStatus.REJECTED;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Transaction that = (Transaction) o;
        return Objects.equals(transactionId, that.transactionId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(transactionId);
    }

    @Override
    public String toString() {
        return "Transaction{id=" + transactionId + ", amount=" + amount + ", type=" + type + ", status=" + status + "}";
    }
}
