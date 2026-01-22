package com.distributedbank.concurrency;

import com.distributedbank.transaction.model.Transaction;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class ConcurrentTransactionExecutor {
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
            if (!thread.isAlive()) {
                thread.start();
            }
        }
    }
}
