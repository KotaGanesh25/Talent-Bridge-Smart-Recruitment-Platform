package com.placement.dao;

import com.placement.db.DBConfig;

import java.sql.*;
import java.util.*;

public class DriveDAO {

    public int create(int companyId, String roleTitle, String driveDate, String location,
                       String deadline, String status) throws SQLException {
        String sql = "INSERT INTO placement_drives(company_id,role_title,drive_date,location,registration_deadline,status) VALUES (?,?,?,?,?,?)";
        try (Connection con = DBConfig.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, companyId);
            ps.setString(2, roleTitle);
            ps.setDate(3, java.sql.Date.valueOf(driveDate));
            ps.setString(4, location);
            ps.setDate(5, java.sql.Date.valueOf(deadline));
            ps.setString(6, status == null ? "Upcoming" : status);
            ps.executeUpdate();
            ResultSet rs = ps.getGeneratedKeys();
            rs.next();
            return rs.getInt(1);
        }
    }

    public List<Map<String, Object>> getAll() throws SQLException {
        String sql = "SELECT d.*, c.name AS company_name, c.package_lpa FROM placement_drives d " +
                "JOIN companies c ON d.company_id = c.company_id ORDER BY d.drive_date DESC";
        List<Map<String, Object>> list = new ArrayList<>();
        try (Connection con = DBConfig.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(rowToMap(rs));
        }
        return list;
    }

    public Map<String, Object> getById(int id) throws SQLException {
        String sql = "SELECT d.*, c.name AS company_name, c.package_lpa FROM placement_drives d " +
                "JOIN companies c ON d.company_id = c.company_id WHERE d.drive_id=?";
        try (Connection con = DBConfig.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rowToMap(rs);
            return null;
        }
    }

    public void updateStatus(int id, String status) throws SQLException {
        String sql = "UPDATE placement_drives SET status=? WHERE drive_id=?";
        try (Connection con = DBConfig.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setInt(2, id);
            ps.executeUpdate();
        }
    }

    private Map<String, Object> rowToMap(ResultSet rs) throws SQLException {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("drive_id", rs.getInt("drive_id"));
        m.put("company_id", rs.getInt("company_id"));
        m.put("company_name", rs.getString("company_name"));
        m.put("package_lpa", rs.getDouble("package_lpa"));
        m.put("role_title", rs.getString("role_title"));
        m.put("drive_date", rs.getDate("drive_date").toString());
        m.put("location", rs.getString("location"));
        m.put("registration_deadline", rs.getDate("registration_deadline").toString());
        m.put("status", rs.getString("status"));
        return m;
    }
}
