package com.placement.handlers;

import com.sun.net.httpserver.*;
import com.placement.dao.*;
import com.placement.util.*;

import java.io.IOException;
import java.util.*;

public class AuthHandler implements HttpHandler {
    private final StudentDAO studentDAO = new StudentDAO();
    private final AdminDAO adminDAO = new AdminDAO();

    @Override
    public void handle(HttpExchange ex) throws IOException {
        if (HttpUtil.handleCors(ex)) return;
        String path = ex.getRequestURI().getPath();
        String method = ex.getRequestMethod();
        try {
            if (path.endsWith("/register") && method.equalsIgnoreCase("POST")) {
                register(ex);
            } else if (path.endsWith("/login") && method.equalsIgnoreCase("POST")) {
                login(ex);
            } else {
                HttpUtil.sendError(ex, 404, "Not found");
            }
        } catch (Exception e) {
            HttpUtil.sendError(ex, 400, e.getMessage());
        }
    }

    private void register(HttpExchange ex) throws Exception {
        Map<String, Object> body = Json.parseObj(HttpUtil.readBody(ex));
        String name = (String) body.get("name");
        String email = (String) body.get("email");
        String password = (String) body.get("password");
        String branch = (String) body.get("branch");
        Object cgpaObj = body.get("cgpa");
        Object yearObj = body.get("passing_year");
        int backlogs = ((Number) body.getOrDefault("backlogs", 0L)).intValue();
        String phone = (String) body.getOrDefault("phone", "");

        if (name == null || email == null || password == null || branch == null || cgpaObj == null || yearObj == null) {
            HttpUtil.sendError(ex, 400, "Missing required fields (name, email, password, branch, cgpa, passing_year)");
            return;
        }
        if (studentDAO.emailExists(email)) {
            HttpUtil.sendError(ex, 409, "Email already registered");
            return;
        }
        double cgpa = ((Number) cgpaObj).doubleValue();
        int passingYear = ((Number) yearObj).intValue();

        int id = studentDAO.register(name, email, PasswordUtil.hash(password), branch, cgpa, backlogs, passingYear, phone);
        HttpUtil.send(ex, 201, Json.obj(Json.map("student_id", id, "message", "Registration successful")));
    }

    private void login(HttpExchange ex) throws Exception {
        Map<String, Object> body = Json.parseObj(HttpUtil.readBody(ex));
        String role = (String) body.getOrDefault("role", "student");
        String password = (String) body.get("password");
        if (password == null) { HttpUtil.sendError(ex, 400, "Password is required"); return; }
        String hash = PasswordUtil.hash(password);

        if ("admin".equalsIgnoreCase(role)) {
            String username = (String) body.get("username");
            Map<String, Object> admin = adminDAO.login(username, hash);
            if (admin == null) { HttpUtil.sendError(ex, 401, "Invalid admin credentials"); return; }
            admin.put("role", "admin");
            HttpUtil.send(ex, 200, Json.obj(admin));
        } else {
            String email = (String) body.get("email");
            Map<String, Object> student = studentDAO.login(email, hash);
            if (student == null) { HttpUtil.sendError(ex, 401, "Invalid email or password"); return; }
            student.put("role", "student");
            HttpUtil.send(ex, 200, Json.obj(student));
        }
    }
}
