package com.distributedbank.concurrency;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class LockManager {
    private final Map<String, Boolean> locks;

    public LockManager() {
        this.locks = new ConcurrentHashMap<>();
    }

    public void acquireLock(String resourceId) {
        locks.putIfAbsent(resourceId, false);

        Object lockObj = getLockObject(resourceId);
        synchronized (lockObj) {
            while (Boolean.TRUE.equals(locks.get(resourceId))) {
                try {
                    lockObj.wait();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    throw new RuntimeException("Thread interrupted while acquiring lock", e);
                }
            }
            locks.put(resourceId, true);
        }
    }

    public void releaseLock(String resourceId) {
        Object lockObj = getLockObject(resourceId);
        synchronized (lockObj) {
            locks.put(resourceId, false);
            lockObj.notifyAll();
        }
    }

    public boolean isLocked(String resourceId) {
        return locks.getOrDefault(resourceId, false);
    }

    private Object getLockObject(String resourceId) {
        return resourceId.intern();
    }
}
