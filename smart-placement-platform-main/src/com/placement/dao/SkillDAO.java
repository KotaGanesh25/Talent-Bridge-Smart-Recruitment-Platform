package com.placement.dao;

import com.placement.db.DBConfig;

import java.sql.*;
import java.util.*;

public class SkillDAO {

    public List<Map<String, Object>> getAll() throws SQLException {
        String sql = "SELECT * FROM skills ORDER BY skill_name";
        List<Map<String, Object>> list = new ArrayList<>();
        try (Connection con = DBConfig.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Map<String, Object> m = new LinkedHashMap<>();
                m.put("skill_id", rs.getInt("skill_id"));
                m.put("skill_name", rs.getString("skill_name"));
                list.add(m);
            }
        }
        return list;
    }

    public int getOrCreate(String name) throws SQLException {
        try (Connection con = DBConfig.getConnection()) {
            try (PreparedStatement ps = con.prepareStatement("SELECT skill_id FROM skills WHERE skill_name=?")) {
                ps.setString(1, name.trim());
                ResultSet rs = ps.executeQuery();
                if (rs.next()) return rs.getInt(1);
            }
            try (PreparedStatement ins = con.prepareStatement(
                    "INSERT INTO skills(skill_name) VALUES (?)", Statement.RETURN_GENERATED_KEYS)) {
                ins.setString(1, name.trim());
                ins.executeUpdate();
                ResultSet rs = ins.getGeneratedKeys();
                rs.next();
                return rs.getInt(1);
            }
        }
    }
}
