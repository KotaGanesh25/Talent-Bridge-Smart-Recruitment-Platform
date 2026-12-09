package com.placement.dao;

import com.placement.db.DBConfig;

import java.sql.*;
import java.util.*;

public class ApplicationDAO {

    public int apply(int studentId, int driveId) throws SQLException {
        String check = "SELECT application_id FROM applications WHERE student_id=? AND drive_id=?";
        try (Connection con = DBConfig.getConnection()) {
            try (PreparedStatement ps = con.prepareStatement(check)) {
                ps.setInt(1, studentId);
                ps.setInt(2, driveId);
                ResultSet rs = ps.executeQuery();
                if (rs.next()) throw new SQLException("You have already applied to this drive");
            }
            String sql = "INSERT INTO applications(student_id,drive_id,stage) VALUES (?,?,'Applied')";
            try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setInt(1, studentId);
                ps.setInt(2, driveId);
                ps.executeUpdate();
                ResultSet rs = ps.getGeneratedKeys();
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    public List<Map<String, Object>> getByStudent(int studentId) throws SQLException {
        String sql = "SELECT a.*, d.role_title, d.drive_date, d.status AS drive_status, c.name AS company_name, c.package_lpa " +
                "FROM applications a JOIN placement_drives d ON a.drive_id=d.drive_id " +
                "JOIN companies c ON d.company_id=c.company_id WHERE a.student_id=? ORDER BY a.applied_on DESC";
        List<Map<String, Object>> list = new ArrayList<>();
        try (Connection con = DBConfig.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Map<String, Object> m = new LinkedHashMap<>();
                m.put("application_id", rs.getInt("application_id"));
                m.put("drive_id", rs.getInt("drive_id"));
                m.put("role_title", rs.getString("role_title"));
                m.put("company_name", rs.getString("company_name"));
                m.put("package_lpa", rs.getDouble("package_lpa"));
                m.put("drive_date", rs.getDate("drive_date").toString());
                m.put("drive_status", rs.getString("drive_status"));
                m.put("stage", rs.getString("stage"));
                m.put("remarks", rs.getString("remarks"));
                m.put("applied_on", rs.getTimestamp("applied_on").toString());
                list.add(m);
            }
        }
        return list;
    }

    public List<Map<String, Object>> getByDrive(int driveId) throws SQLException {
        String sql = "SELECT a.*, s.name AS student_name, s.email, s.branch, s.cgpa " +
                "FROM applications a JOIN students s ON a.student_id=s.student_id WHERE a.drive_id=? ORDER BY a.applied_on DESC";
        List<Map<String, Object>> list = new ArrayList<>();
        try (Connection con = DBConfig.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, driveId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Map<String, Object> m = new LinkedHashMap<>();
                m.put("application_id", rs.getInt("application_id"));
                m.put("student_id", rs.getInt("student_id"));
                m.put("student_name", rs.getString("student_name"));
                m.put("email", rs.getString("email"));
                m.put("branch", rs.getString("branch"));
                m.put("cgpa", rs.getDouble("cgpa"));
                m.put("stage", rs.getString("stage"));
                m.put("remarks", rs.getString("remarks"));
                m.put("applied_on", rs.getTimestamp("applied_on").toString());
                list.add(m);
            }
        }
        return list;
    }

    public void updateStage(int applicationId, String stage, String remarks) throws SQLException {
        String sql = "UPDATE applications SET stage=?, remarks=? WHERE application_id=?";
        try (Connection con = DBConfig.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, stage);
            ps.setString(2, remarks);
            ps.setInt(3, applicationId);
            ps.executeUpdate();
        }
    }
}
