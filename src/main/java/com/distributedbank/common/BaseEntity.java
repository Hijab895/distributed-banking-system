package com.distributedbank.common;
import java.time.LocalDateTime;
import java.util.UUID;
public abstract class BaseEntity implements Identifiable, TimeStamped {
    protected final String id;
    protected final LocalDateTime createdAt;
    protected LocalDateTime updatedAt;

    public BaseEntity() {
        this.id = UUID.randomUUID().toString();
        this.createdAt = LocalDateTime.now();
        this.updatedAt = this.createdAt;
    }
    public BaseEntity(String id, LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    @Override
    public String getId() {
        return id;
    }

    @Override
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    @Override
    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    protected void touch() {
    this.updatedAt = LocalDateTime.now();
    // Updates the updatedAt timestamp to current time.
    //call this method whenever entity state change.
}
// this class used  by  Bank, Branch, Ledger, Account,Transaction and auditlog.
}