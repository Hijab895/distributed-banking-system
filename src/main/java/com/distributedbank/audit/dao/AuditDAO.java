package com.distributedbank.audit.dao;

import com.distributedbank.audit.model.*;
import com.distributedbank.common.DatabaseManager;
import java.sql.*;

public class AuditDAO {

    private static final String INSERT_SQL = 
        "INSERT INTO audit_logs (" +
        "   id, created_at, updated_at, message, log_type, " +
        "   transaction_id, user_id, event_type, failure_type" +
        ") VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

    public void save(AuditLog log) throws SQLException {
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(INSERT_SQL)) {
            
            pstmt.setString(1, log.getId());
            pstmt.setTimestamp(2, Timestamp.valueOf(log.getCreatedAt()));
            pstmt.setTimestamp(3, Timestamp.valueOf(log.getUpdatedAt()));
            pstmt.setString(4, log.getMessage());

            if (log instanceof TransactionLog) {
                TransactionLog txLog = (TransactionLog) log;
                pstmt.setString(5, "TRANSACTION");
                pstmt.setString(6, txLog.getTransactionId());
                pstmt.setNull(7, Types.VARCHAR);
                pstmt.setNull(8, Types.VARCHAR);
                pstmt.setNull(9, Types.VARCHAR);

            } else if (log instanceof SecurityLog) {
                SecurityLog secLog = (SecurityLog) log;
                pstmt.setString(5, "SECURITY");
                pstmt.setNull(6, Types.VARCHAR);
                pstmt.setString(7, secLog.getUserId());
                pstmt.setString(8, secLog.getEventType());
                pstmt.setNull(9, Types.VARCHAR);

            } else if (log instanceof FailureLog) {
                FailureLog failLog = (FailureLog) log;
                pstmt.setString(5, "FAILURE");
                pstmt.setString(6, failLog.getTransactionId());
                pstmt.setNull(7, Types.VARCHAR);
                pstmt.setNull(8, Types.VARCHAR);
                pstmt.setString(9, failLog.getFailureType());

            } else {
                throw new IllegalArgumentException("Unknown AuditLog type: " + log.getClass().getName());
            }

            pstmt.executeUpdate();
        }
    }
}
