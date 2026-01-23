package com.distributedbank.concurrency;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public class DeadlockDetector {

private static DeadlockDetector instance;
    
private final Map<String, Set<String>> waitForGraph;
    
private DeadlockDetector() {
        this.waitForGraph = new ConcurrentHashMap<>();
}
public static synchronized DeadlockDetector getInstance() {
        if (instance == null) {
            instance = new DeadlockDetector();
       }
        return instance;
}
    
public boolean detectDeadlock() {
        for (String node : waitForGraph.keySet()) {
            if (hasCycle(node, new HashSet<>(), new HashSet<>())) {
                return true;
            }
    }
        return false;
    }
    
    public void resolveDeadlock() {
        // UML does not define the exact resolution strategy,
        // so we safely clear the graph when a deadlock is detected.
        if (detectDeadlock()) {
            waitForGraph.clear();
        }
}
    
private boolean hasCycle(String node, Set<String> visited, Set<String> stack) {
        if (stack.contains(node)) return true;
        if (visited.contains(node)) return false;
        visited.add(node);
        stack.add(node);
        Set<String> neighbors = waitForGraph.get(node);
        if (neighbors != null) {
            for (String n : neighbors) {
                if (hasCycle(n, visited, stack)) return true;
            }
    }
        stack.remove(node);
        return false;
    }
    
    // Helpers to build the wait-for graph (safe + useful)
    public void addWaitForEdge(String waitingThread, String holdingThread) {
        waitForGraph.putIfAbsent(waitingThread, ConcurrentHashMap.newKeySet());
        waitForGraph.get(waitingThread).add(holdingThread);
    }
    
    public void removeWaitForEdge(String waitingThread, String holdingThread) {
        Set<String> edges = waitForGraph.get(waitingThread);
        if (edges != null) {
            edges.remove(holdingThread);
            if (edges.isEmpty()) {
                waitForGraph.remove(waitingThread);
            }
        }
    }
}
