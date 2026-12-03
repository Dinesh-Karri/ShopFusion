package com.shopfusion.dao;

import com.shopfusion.model.AdminActivityLog;

import java.sql.Connection;
import java.sql.SQLException;

/**
 * Data Access Object for recording administrative activity and audit events.
 */
public interface AdminActivityLogDAO {

    /**
     * Inserts an activity log entry participating in an active transaction.
     *
     * @param conn Active DB connection
     * @param log  AdminActivityLog entity
     * @throws SQLException on database error
     */
    void logActivity(Connection conn, AdminActivityLog log) throws SQLException;

    /**
     * Inserts an activity log entry with auto-committed connection.
     *
     * @param log AdminActivityLog entity
     */
    void logActivity(AdminActivityLog log);

    /**
     * Convenience method to insert an activity log entry.
     *
     * @param adminId     Administrator user ID
     * @param action      Action identifier (e.g. REVIEW_APPROVED, REVIEW_REJECTED)
     * @param entityType  Target entity type (e.g. PRODUCT_REVIEW)
     * @param entityId    Target entity ID
     * @param description Human-readable audit description
     * @param ipAddress   Client IP address
     */
    void logActivity(Long adminId, String action, String entityType, Long entityId,
                     String description, String ipAddress);

    /**
     * Retrieves recent admin activity logs ordered by timestamp descending.
     *
     * @param limit maximum logs to return
     * @return list of AdminActivityLog entries
     */
    default java.util.List<AdminActivityLog> getRecentLogs(int limit) {
        return java.util.Collections.emptyList();
    }
}
