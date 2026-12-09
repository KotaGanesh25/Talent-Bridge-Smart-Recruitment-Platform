package com.placement.dao;

import com.placement.db.DBConfig;

import java.sql.*;
import java.util.*;

public class AnalyticsDAO {

    public Map<String, Object> overview() throws SQLException {
        Map<String, Object> m = new LinkedHashMap<>();
        try (Connection con = DBConfig.getConnection(); Statement st = con.createStatement()) {
            m.put("total_students", scalar(st, "SELECT COUNT(*) FROM students"));
            m.put("total_companies", scalar(st, "SELECT COUNT(*) FROM companies"));
            m.put("total_drives", scalar(st, "SELECT COUNT(*) FROM placement_drives"));
            m.put("total_applications", scalar(st, "SELECT COUNT(*) FROM applications"));
            m.put("total_selected", scalar(st, "SELECT COUNT(*) FROM applications WHERE stage='Selected'"));
            m.put("total_rejected", scalar(st, "SELECT COUNT(*) FROM applications WHERE stage='Rejected'"));
        }
        return m;
    }

    public List<Map<String, Object>> companyWise() throws SQLException {
        String sql = "SELECT c.name AS company_name, " +
                "COUNT(a.application_id) AS applied, " +
                "SUM(CASE WHEN a.stage='Shortlisted' THEN 1 ELSE 0 END) AS shortlisted, " +
                "SUM(CASE WHEN a.stage='Interview' THEN 1 ELSE 0 END) AS interview, " +
                "SUM(CASE WHEN a.stage='Selected' THEN 1 ELSE 0 END) AS selected, " +
                "SUM(CASE WHEN a.stage='Rejected' THEN 1 ELSE 0 END) AS rejected " +
                "FROM companies c LEFT JOIN placement_drives d ON c.company_id=d.company_id " +
                "LEFT JOIN applications a ON a.drive_id=d.drive_id " +
                "GROUP BY c.company_id, c.name ORDER BY selected DESC";
        List<Map<String, Object>> list = new ArrayList<>();
        try (Connection con = DBConfig.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Map<String, Object> m = new LinkedHashMap<>();
                m.put("company_name", rs.getString("company_name"));
                m.put("applied", rs.getInt("applied"));
                m.put("shortlisted", rs.getInt("shortlisted"));
                m.put("interview", rs.getInt("interview"));
                m.put("selected", rs.getInt("selected"));
                m.put("rejected", rs.getInt("rejected"));
                list.add(m);
            }
        }
        return list;
    }

    public List<Map<String, Object>> branchWise() throws SQLException {
        String sql = "SELECT s.branch, COUNT(DISTINCT s.student_id) AS total_students, " +
                "SUM(CASE WHEN a.stage='Selected' THEN 1 ELSE 0 END) AS selected " +
                "FROM students s LEFT JOIN applications a ON a.student_id=s.student_id " +
                "GROUP BY s.branch";
        List<Map<String, Object>> list = new ArrayList<>();
        try (Connection con = DBConfig.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Map<String, Object> m = new LinkedHashMap<>();
                m.put("branch", rs.getString("branch"));
                m.put("total_students", rs.getInt("total_students"));
                m.put("selected", rs.getInt("selected"));
                list.add(m);
            }
        }
        return list;
    }

    private int scalar(Statement st, String sql) throws SQLException {
        ResultSet rs = st.executeQuery(sql);
        rs.next();
        return rs.getInt(1);
    }
}
