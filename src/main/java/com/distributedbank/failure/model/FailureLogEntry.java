package com.distributedbank.failure.model;

import java.time.LocalDateTime;

/**
 * Represents a failure log entry from the database
 * Data transfer object for DAO query results
 *
 * @author Ahmad Hassan
 * @version 1.0
 */
public class FailureLogEntry {

    private final String id;
    private final LocalDateTime createdAt;
    private final String message;
    private final String failureType;
    private final String transactionId;

    /**
     * Constructor
     *
     * @param id Log entry ID
     * @param createdAt When failure occurred
     * @param message Failure message
     * @param failureType Type of failure
     * @param transactionId Related transaction ID
     */
    public FailureLogEntry(String id, LocalDateTime createdAt, String message,
                           String failureType, String transactionId) {
        this.id = id;
        this.createdAt = createdAt;
        this.message = message;
        this.failureType = failureType;
        this.transactionId = transactionId;
    }

    public String getId() {
        return id;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public String getMessage() {
        return message;
    }

    public String getFailureType() {
        return failureType;
    }

    public String getTransactionId() {
        return transactionId;
    }

    @Override
    public String toString() {
        return String.format("[%s] %s - %s (Transaction: %s)",
                createdAt, failureType, message, transactionId);
    }
}