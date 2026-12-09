package com.placement.dao;

import com.placement.db.DBConfig;

import java.sql.*;
import java.util.*;

public class AdminDAO {

    public Map<String, Object> login(String username, String passwordHash) throws SQLException {
        String sql = "SELECT admin_id, username FROM admins WHERE username=? AND password=?";
        try (Connection con = DBConfig.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, passwordHash);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                Map<String, Object> m = new LinkedHashMap<>();
                m.put("admin_id", rs.getInt("admin_id"));
                m.put("username", rs.getString("username"));
                return m;
            }
            return null;
        }
    }
}
