package com.placement.dao;

import com.placement.db.DBConfig;

import java.sql.*;
import java.util.*;

public class CompanyDAO {

    public int create(String name, String description, double minCgpa, int maxBacklogs,
                       String allowedBranches, double packageLpa) throws SQLException {
        String sql = "INSERT INTO companies(name,description,min_cgpa,max_backlogs,allowed_branches,package_lpa) VALUES (?,?,?,?,?,?)";
        try (Connection con = DBConfig.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, name);
            ps.setString(2, description);
            ps.setDouble(3, minCgpa);
            ps.setInt(4, maxBacklogs);
            ps.setString(5, allowedBranches);
            ps.setDouble(6, packageLpa);
            ps.executeUpdate();
            ResultSet rs = ps.getGeneratedKeys();
            rs.next();
            return rs.getInt(1);
        }
    }

    public void setRequiredSkills(int companyId, List<Integer> skillIds) throws SQLException {
        try (Connection con = DBConfig.getConnection()) {
            con.setAutoCommit(false);
            try (PreparedStatement del = con.prepareStatement("DELETE FROM company_required_skills WHERE company_id=?")) {
                del.setInt(1, companyId);
                del.executeUpdate();
            }
            try (PreparedStatement ins = con.prepareStatement(
                    "INSERT INTO company_required_skills(company_id,skill_id) VALUES (?,?)")) {
                for (int sid : skillIds) {
                    ins.setInt(1, companyId);
                    ins.setInt(2, sid);
                    ins.addBatch();
                }
                ins.executeBatch();
            }
            con.commit();
        }
    }

    public List<Map<String, Object>> getRequiredSkills(int companyId) throws SQLException {
        String sql = "SELECT s.skill_id, s.skill_name FROM company_required_skills c " +
                "JOIN skills s ON c.skill_id = s.skill_id WHERE c.company_id=?";
        List<Map<String, Object>> list = new ArrayList<>();
        try (Connection con = DBConfig.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, companyId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Map<String, Object> m = new LinkedHashMap<>();
                m.put("skill_id", rs.getInt("skill_id"));
                m.put("skill_name", rs.getString("skill_name"));
                list.add(m);
            }
        }
        return list;
    }

    public List<Map<String, Object>> getAll() throws SQLException {
        String sql = "SELECT * FROM companies ORDER BY company_id DESC";
        List<Map<String, Object>> list = new ArrayList<>();
        try (Connection con = DBConfig.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Map<String, Object> m = rowToMap(rs);
                m.put("required_skills", getRequiredSkills((Integer) m.get("company_id")));
                list.add(m);
            }
        }
        return list;
    }

    public Map<String, Object> getById(int id) throws SQLException {
        String sql = "SELECT * FROM companies WHERE company_id=?";
        try (Connection con = DBConfig.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                Map<String, Object> m = rowToMap(rs);
                m.put("required_skills", getRequiredSkills(id));
                return m;
            }
            return null;
        }
    }

    /**
     * Core "smart matching" feature: finds students who satisfy a company's
     * CGPA, backlog and branch eligibility criteria.
     */
    public List<Map<String, Object>> getEligibleStudents(int companyId) throws SQLException {
        Map<String, Object> company = getById(companyId);
        if (company == null) return new ArrayList<>();
        String sql = "SELECT * FROM students WHERE cgpa >= ? AND backlogs <= ? AND FIND_IN_SET(branch, ?) > 0";
        List<Map<String, Object>> list = new ArrayList<>();
        try (Connection con = DBConfig.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setDouble(1, (Double) company.get("min_cgpa"));
            ps.setInt(2, (Integer) company.get("max_backlogs"));
            ps.setString(3, (String) company.get("allowed_branches"));
            ResultSet rs = ps.executeQuery();
            StudentDAO sdao = new StudentDAO();
            while (rs.next()) {
                int sid = rs.getInt("student_id");
                Map<String, Object> m = new LinkedHashMap<>();
                m.put("student_id", sid);
                m.put("name", rs.getString("name"));
                m.put("email", rs.getString("email"));
                m.put("branch", rs.getString("branch"));
                m.put("cgpa", rs.getDouble("cgpa"));
                m.put("backlogs", rs.getInt("backlogs"));
                m.put("skills", sdao.getSkills(sid));
                list.add(m);
            }
        }
        return list;
    }

    private Map<String, Object> rowToMap(ResultSet rs) throws SQLException {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("company_id", rs.getInt("company_id"));
        m.put("name", rs.getString("name"));
        m.put("description", rs.getString("description"));
        m.put("min_cgpa", rs.getDouble("min_cgpa"));
        m.put("max_backlogs", rs.getInt("max_backlogs"));
        m.put("allowed_branches", rs.getString("allowed_branches"));
        m.put("package_lpa", rs.getDouble("package_lpa"));
        return m;
    }
}
