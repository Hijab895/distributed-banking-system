package com.distributedbank.concurrency;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class LockManager {
    private static LockManager instance;
    private final Map<String, LockableResource> locks = new ConcurrentHashMap<>();
    
    private LockManager() { 
       // this.locks = new ConcurrentHashMap<>(); 
}
    
public static synchronized LockManager getInstance() {
        if (instance == null) {
            instance = new LockManager();
        }
        return instance;
}
    
public void acquireLock(String resourceId) {
        LockableResource resource = locks.computeIfAbsent(resourceId, LockableResource::new);
        resource.lock(); // Uses LockableResource's synchronized lock method
}
public void releaseLock(String resourceId) {
        LockableResource resource = locks.get(resourceId);
        if (resource != null) {
            resource.unlock();
        }
}
public boolean isLocked(String resourceId) {
        LockableResource resource = locks.get(resourceId);
        return resource != null && resource.isLocked();
}
    
public LockableResource getLockableResource(String resourceId) {
        return locks.computeIfAbsent(resourceId, LockableResource::new);
}
}
