package com.shopfusion.dao.impl;

import com.shopfusion.dao.AddressDAO;
import com.shopfusion.model.UserAddress;
import com.shopfusion.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AddressDAOImpl implements AddressDAO {

    @Override
    public List<UserAddress> findAddressesByUserId(Long userId) {
        List<UserAddress> list = new ArrayList<>();
        if (userId == null || userId <= 0) {
            return list;
        }

        String sql = """
            SELECT id, user_id, full_name, phone, address_line1, address_line2,
                   city, state, pincode, country, address_type, is_default, created_at
            FROM user_addresses
            WHERE user_id = ?
            ORDER BY is_default DESC, id DESC
            """;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, userId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapAddress(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    @Override
    public UserAddress findAddressByIdAndUserId(Long addressId, Long userId) {
        if (addressId == null || userId == null) {
            return null;
        }

        String sql = """
            SELECT id, user_id, full_name, phone, address_line1, address_line2,
                   city, state, pincode, country, address_type, is_default, created_at
            FROM user_addresses
            WHERE id = ? AND user_id = ?
            LIMIT 1
            """;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, addressId);
            ps.setLong(2, userId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapAddress(rs);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    @Override
    public Long createAddress(UserAddress address) {
        if (address == null || address.getUserId() == null) {
            return null;
        }

        String sql = """
            INSERT INTO user_addresses (
                user_id, full_name, phone, address_line1, address_line2,
                city, state, pincode, country, address_type, is_default
            ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
            """;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setLong(1, address.getUserId());
            ps.setString(2, address.getFullName());
            ps.setString(3, address.getPhone());
            ps.setString(4, address.getAddressLine1());
            ps.setString(5, address.getAddressLine2());
            ps.setString(6, address.getCity());
            ps.setString(7, address.getState());
            ps.setString(8, address.getPincode());
            ps.setString(9, address.getCountry() != null ? address.getCountry() : "India");
            ps.setString(10, address.getAddressType() != null ? address.getAddressType() : "HOME");
            ps.setBoolean(11, address.isDefault());

            int affectedRows = ps.executeUpdate();
            if (affectedRows > 0) {
                try (ResultSet generatedKeys = ps.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        long generatedId = generatedKeys.getLong(1);
                        address.setId(generatedId);
                        return generatedId;
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    private UserAddress mapAddress(ResultSet rs) throws SQLException {
        UserAddress a = new UserAddress();
        a.setId(rs.getLong("id"));
        a.setUserId(rs.getLong("user_id"));
        a.setFullName(rs.getString("full_name"));
        a.setPhone(rs.getString("phone"));
        a.setAddressLine1(rs.getString("address_line1"));
        a.setAddressLine2(rs.getString("address_line2"));
        a.setCity(rs.getString("city"));
        a.setState(rs.getString("state"));
        a.setPincode(rs.getString("pincode"));
        a.setCountry(rs.getString("country"));
        a.setAddressType(rs.getString("address_type"));
        a.setDefault(rs.getBoolean("is_default"));
        Timestamp ca = rs.getTimestamp("created_at");
        if (ca != null) a.setCreatedAt(ca.toLocalDateTime());
        return a;
    }
}
