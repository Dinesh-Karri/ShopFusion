package com.shopfusion.dao.impl;

import com.shopfusion.dao.AdminActivityLogDAO;
import com.shopfusion.model.AdminActivityLog;
import com.shopfusion.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Implementation of AdminActivityLogDAO persisting administrative audit logs.
 */
public class AdminActivityLogDAOImpl implements AdminActivityLogDAO {

    private static final Logger LOGGER = Logger.getLogger(AdminActivityLogDAOImpl.class.getName());

    @Override
    public void logActivity(Connection conn, AdminActivityLog log) throws SQLException {
        if (log == null || log.getAdminId() == null || log.getAction() == null) {
            return;
        }

        String sql = """
            INSERT INTO admin_activity_logs (
                admin_id, action, entity_type, entity_id, description, ip_address
            ) VALUES (?, ?, ?, ?, ?, ?)
            """;

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, log.getAdminId());
            ps.setString(2, log.getAction());
            ps.setString(3, log.getEntityType());
            if (log.getEntityId() != null) {
                ps.setLong(4, log.getEntityId());
            } else {
                ps.setNull(4, java.sql.Types.BIGINT);
            }
            ps.setString(5, log.getDescription());
            ps.setString(6, log.getIpAddress());

            ps.executeUpdate();
        }
    }

    @Override
    public void logActivity(AdminActivityLog log) {
        try (Connection conn = DBConnection.getConnection()) {
            logActivity(conn, log);
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Failed to persist admin activity log", e);
        }
    }

    @Override
    public void logActivity(Long adminId, String action, String entityType, Long entityId,
                            String description, String ipAddress) {
        AdminActivityLog log = new AdminActivityLog(adminId, action, entityType, entityId, description, ipAddress);
        logActivity(log);
    }

    @Override
    public java.util.List<AdminActivityLog> getRecentLogs(int limit) {
        java.util.List<AdminActivityLog> logs = new java.util.ArrayList<>();
        int boundedLimit = (limit <= 0) ? 20 : Math.min(limit, 100);
        String sql = """
            SELECT id, admin_id, action, entity_type, entity_id, description, ip_address, created_at
            FROM admin_activity_logs
            ORDER BY created_at DESC, id DESC
            LIMIT ?
            """;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, boundedLimit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    AdminActivityLog item = new AdminActivityLog();
                    item.setId(rs.getLong("id"));
                    item.setAdminId(rs.getLong("admin_id"));
                    item.setAction(rs.getString("action"));
                    item.setEntityType(rs.getString("entity_type"));
                    long entityId = rs.getLong("entity_id");
                    if (!rs.wasNull()) {
                        item.setEntityId(entityId);
                    }
                    item.setDescription(rs.getString("description"));
                    item.setIpAddress(rs.getString("ip_address"));
                    item.setCreatedAt(rs.getTimestamp("created_at"));
                    logs.add(item);
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Failed to fetch recent admin activity logs", e);
        }
        return logs;
    }
}
