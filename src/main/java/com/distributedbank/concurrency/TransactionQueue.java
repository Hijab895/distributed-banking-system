package com.distributedbank.concurrency;

import com.distributedbank.transaction.model.Transaction;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;

public class TransactionQueue {
    private final Queue<Transaction> queue;

    public TransactionQueue() {
        this.queue = new ConcurrentLinkedQueue<>();
    }

    public void enqueue(Transaction t) {
        if (t != null) {
            queue.offer(t);
        }
    }

    public Transaction dequeue() {
        return queue.poll();
    }

    public void processNext() {
        Transaction t = dequeue();
        if (t != null) {
            t.execute();
        }
    }
}
