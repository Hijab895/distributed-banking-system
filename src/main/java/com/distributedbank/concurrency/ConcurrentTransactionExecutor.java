package com.distributedbank.concurrency;

import com.distributedbank.transaction.model.Transaction;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class ConcurrentTransactionExecutor {

    // Tracks active threads
    private final List<Thread> threads;

    public ConcurrentTransactionExecutor() {
        this.threads = new CopyOnWriteArrayList<>();
    }

    public void executeTransaction(Transaction t) {
        if (t == null) return;

        Thread thread = new Thread(t::execute);
        threads.add(thread);
        thread.start();
    }

    public void executeAll() {
        for (Thread thread : threads) {
            try {
                thread.join(); // wait for completion
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new RuntimeException("Interrupted while waiting for transaction thread", e);
            }
        }
        threads.clear(); // clear list after all threads complete
    }

    public int getActiveThreadCount() {
        return threads.size();
    }
}
