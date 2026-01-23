package com.distributedbank.concurrency;

public class LockableResource {
    private final String resourceId;
    private boolean locked;

    public LockableResource(String resourceId) {
        this.resourceId = resourceId;
        this.locked = false;
    }

    public String getId() {
        return this.resourceId;
    }

    public synchronized void lock() {
        while (locked) {
            try {
                wait();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new RuntimeException("Thread interrupted while waiting for lock", e);
            }
        }
        locked = true;
    }

    public synchronized void unlock() {
        locked = false;
        notifyAll();
    }
    //added this so LockManager can check the lock state
     public synchronized boolean isLocked() {
        return locked;
    }

    
}
