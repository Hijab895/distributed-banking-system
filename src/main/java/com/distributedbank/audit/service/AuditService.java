package com.distributedbank.audit.service;

import com.distributedbank.audit.dao.AuditDAO;
import com.distributedbank.audit.model.*;
import com.distributedbank.transaction.model.Transaction;
import java.sql.SQLException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class AuditService {

    private static final AuditDAO dao = new AuditDAO();
    private static final ExecutorService asyncLogExecutor = Executors.newSingleThreadExecutor();

    public static void recordTransaction(Transaction tx, String note) {
        TransactionLog log = new TransactionLog(
            "Transaction [" + tx.getState() + "]: " + note, 
            tx.getId()
        );
        saveAsync(log);
    }

    public static void logSecurityEvent(String userId, String eventType) {
        SecurityLog log = new SecurityLog(
            "Security Alert: " + eventType, 
            userId, 
            eventType
        );
        saveAsync(log);
    }

    public static void logFailure(String failureType, String contextMessage) {
        FailureLog log = new FailureLog(
            "System Failure: " + contextMessage,
            failureType,
            null
        );
        saveAsync(log);
    }

    public static void logTransactionFailure(Transaction tx, String failureReason) {
        FailureLog log = new FailureLog(
            "Tx Failed: " + failureReason, 
            "TRANSACTION_FAILURE", 
            tx.getId()
        );
        saveAsync(log);
    }

    private static void saveAsync(AuditLog log) {
        asyncLogExecutor.submit(() -> {
            try {
                dao.save(log);
                System.out.println("[AUDIT] Saved: " + log.getMessage());
            } catch (SQLException e) {
                System.err.println("[AUDIT ERROR] Could not save log: " + e.getMessage());
                e.printStackTrace();
            }
        });
    }
    
    public static void shutdown() {
        asyncLogExecutor.shutdown();
    }
}
