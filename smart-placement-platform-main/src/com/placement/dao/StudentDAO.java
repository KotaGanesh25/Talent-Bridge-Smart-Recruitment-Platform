package com.placement.dao;

import com.placement.db.DBConfig;

import java.sql.*;
import java.util.*;

public class StudentDAO {

    public int register(String name, String email, String passwordHash, String branch,
                         double cgpa, int backlogs, int passingYear, String phone) throws SQLException {
        String sql = "INSERT INTO students(name,email,password,branch,cgpa,backlogs,passing_year,phone) VALUES (?,?,?,?,?,?,?,?)";
        try (Connection con = DBConfig.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, name);
            ps.setString(2, email);
            ps.setString(3, passwordHash);
            ps.setString(4, branch);
            ps.setDouble(5, cgpa);
            ps.setInt(6, backlogs);
            ps.setInt(7, passingYear);
            ps.setString(8, phone);
            ps.executeUpdate();
            ResultSet rs = ps.getGeneratedKeys();
            rs.next();
            return rs.getInt(1);
        }
    }

    public Map<String, Object> login(String email, String passwordHash) throws SQLException {
        String sql = "SELECT * FROM students WHERE email=? AND password=?";
        try (Connection con = DBConfig.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, email);
            ps.setString(2, passwordHash);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rowToMap(rs);
            return null;
        }
    }

    public Map<String, Object> getById(int id) throws SQLException {
        String sql = "SELECT * FROM students WHERE student_id=?";
        try (Connection con = DBConfig.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                Map<String, Object> m = rowToMap(rs);
                m.put("skills", getSkills(id));
                return m;
            }
            return null;
        }
    }

    public List<Map<String, Object>> getAll() throws SQLException {
        String sql = "SELECT * FROM students ORDER BY student_id DESC";
        List<Map<String, Object>> list = new ArrayList<>();
        try (Connection con = DBConfig.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Map<String, Object> m = rowToMap(rs);
                m.put("skills", getSkills((Integer) m.get("student_id")));
                list.add(m);
            }
        }
        return list;
    }

    public List<Map<String, Object>> getSkills(int studentId) throws SQLException {
        String sql = "SELECT s.skill_id, s.skill_name, ss.proficiency FROM student_skills ss " +
                "JOIN skills s ON ss.skill_id = s.skill_id WHERE ss.student_id=?";
        List<Map<String, Object>> list = new ArrayList<>();
        try (Connection con = DBConfig.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Map<String, Object> m = new LinkedHashMap<>();
                m.put("skill_id", rs.getInt("skill_id"));
                m.put("skill_name", rs.getString("skill_name"));
                m.put("proficiency", rs.getString("proficiency"));
                list.add(m);
            }
        }
        return list;
    }

    public void setSkills(int studentId, List<Integer> skillIds, String proficiency) throws SQLException {
        try (Connection con = DBConfig.getConnection()) {
            con.setAutoCommit(false);
            try (PreparedStatement del = con.prepareStatement("DELETE FROM student_skills WHERE student_id=?")) {
                del.setInt(1, studentId);
                del.executeUpdate();
            }
            try (PreparedStatement ins = con.prepareStatement(
                    "INSERT INTO student_skills(student_id,skill_id,proficiency) VALUES (?,?,?)")) {
                for (int sid : skillIds) {
                    ins.setInt(1, studentId);
                    ins.setInt(2, sid);
                    ins.setString(3, (proficiency == null || proficiency.isEmpty()) ? "Intermediate" : proficiency);
                    ins.addBatch();
                }
                ins.executeBatch();
            }
            con.commit();
        }
    }

    public boolean emailExists(String email) throws SQLException {
        String sql = "SELECT student_id FROM students WHERE email=?";
        try (Connection con = DBConfig.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, email);
            ResultSet rs = ps.executeQuery();
            return rs.next();
        }
    }

    private Map<String, Object> rowToMap(ResultSet rs) throws SQLException {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("student_id", rs.getInt("student_id"));
        m.put("name", rs.getString("name"));
        m.put("email", rs.getString("email"));
        m.put("branch", rs.getString("branch"));
        m.put("cgpa", rs.getDouble("cgpa"));
        m.put("backlogs", rs.getInt("backlogs"));
        m.put("passing_year", rs.getInt("passing_year"));
        m.put("phone", rs.getString("phone"));
        return m;
    }
}
