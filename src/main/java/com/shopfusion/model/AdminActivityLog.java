package com.shopfusion.model;

import java.io.Serializable;
import java.sql.Timestamp;

/**
 * Domain entity representing an administrative audit log.
 * Maps to the `admin_activity_logs` database table.
 */
public class AdminActivityLog implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;
    private Long adminId;
    private String action;
    private String entityType;
    private Long entityId;
    private String description;
    private String ipAddress;
    private Timestamp createdAt;

    public AdminActivityLog() {
    }

    public AdminActivityLog(Long adminId, String action, String entityType, Long entityId,
                            String description, String ipAddress) {
        this.adminId = adminId;
        this.action = action;
        this.entityType = entityType;
        this.entityId = entityId;
        this.description = description;
        this.ipAddress = ipAddress;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getAdminId() {
        return adminId;
    }

    public void setAdminId(Long adminId) {
        this.adminId = adminId;
    }

    public String getAction() {
        return action;
    }

    public void setAction(String action) {
        this.action = action;
    }

    public String getEntityType() {
        return entityType;
    }

    public void setEntityType(String entityType) {
        this.entityType = entityType;
    }

    public Long getEntityId() {
        return entityId;
    }

    public void setEntityId(Long entityId) {
        this.entityId = entityId;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getIpAddress() {
        return ipAddress;
    }

    public void setIpAddress(String ipAddress) {
        this.ipAddress = ipAddress;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }
}
