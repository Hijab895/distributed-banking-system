package com.distributedbank.failure.dao;

import com.distributedbank.common.DatabaseManager;
import com.distributedbank.failure.model.FailureLogEntry;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Data Access Object for failure logging and statistics
 * Reads failure data from audit_logs table
 * Note: Writing to audit_logs is done by AuditService
 *
 * @author Ahmad Hassan
 * @version 1.0
 */
public class FailureLogDao {

    /**
     * Get count of failures by type
     *
     * @param failureType Type of failure
     * @return count of failures
     */
    public int getFailureCountByType(String failureType) {
        String sql = "SELECT COUNT(*) FROM audit_logs WHERE failure_type = ? AND log_type = 'FAILURE'";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, failureType);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }

        } catch (SQLException e) {
            System.err.println("[FailureLogDAO ERROR] Failed to get failure count: " + e.getMessage());
        }

        return 0;
    }

    /**
     * Get total count of all failures
     *
     * @return total failure count
     */
    public int getTotalFailureCount() {
        String sql = "SELECT COUNT(*) FROM audit_logs WHERE log_type = 'FAILURE'";

        try (Connection conn = DatabaseManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            if (rs.next()) {
                return rs.getInt(1);
            }

        } catch (SQLException e) {
            System.err.println("[FailureLogDAO ERROR] Failed to get total count: " + e.getMessage());
        }

        return 0;
    }

    /**
     * Get failure statistics grouped by type
     *
     * @return Map of failure type to count
     */
    public Map<String, Integer> getFailureStatistics() {
        Map<String, Integer> statistics = new HashMap<>();
        String sql = "SELECT failure_type, COUNT(*) as count FROM audit_logs " +
                "WHERE log_type = 'FAILURE' AND failure_type IS NOT NULL " +
                "GROUP BY failure_type";

        try (Connection conn = DatabaseManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                String type = rs.getString("failure_type");
                int count = rs.getInt("count");
                statistics.put(type, count);
            }

        } catch (SQLException e) {
            System.err.println("[FailureLogDAO ERROR] Failed to get statistics: " + e.getMessage());
        }

        return statistics;
    }

    /**
     * Get recent failures
     *
     * @param limit Number of recent failures to retrieve
     * @return List of failure log entries
     */
    public List<FailureLogEntry> getRecentFailures(int limit) {
        List<FailureLogEntry> failures = new ArrayList<>();
        String sql = "SELECT id, created_at, message, failure_type, transaction_id " +
                "FROM audit_logs WHERE log_type = 'FAILURE' " +
                "ORDER BY created_at DESC LIMIT ?";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, limit);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    FailureLogEntry entry = new FailureLogEntry(
                            rs.getString("id"),
                            LocalDateTime.parse(rs.getString("created_at")),
                            rs.getString("message"),
                            rs.getString("failure_type"),
                            rs.getString("transaction_id")
                    );
                    failures.add(entry);
                }
            }

        } catch (SQLException e) {
            System.err.println("[FailureLogDAO ERROR] Failed to get recent failures: " + e.getMessage());
        }

        return failures;
    }
}