package com.placement.handlers;

import com.sun.net.httpserver.*;
import com.placement.dao.*;
import com.placement.util.*;

import java.io.IOException;
import java.util.*;

public class StudentHandler implements HttpHandler {
    private final StudentDAO dao = new StudentDAO();

    @Override
    public void handle(HttpExchange ex) throws IOException {
        if (HttpUtil.handleCors(ex)) return;
        String method = ex.getRequestMethod();
        try {
            Map<String, String> params = HttpUtil.queryParams(ex);
            if (method.equalsIgnoreCase("GET")) {
                if (params.containsKey("id")) {
                    Map<String, Object> s = dao.getById(Integer.parseInt(params.get("id")));
                    if (s == null) { HttpUtil.sendError(ex, 404, "Student not found"); return; }
                    HttpUtil.send(ex, 200, Json.obj(s));
                } else {
                    List<Map<String, Object>> list = dao.getAll();
                    HttpUtil.send(ex, 200, Json.arr(list));
                }
            } else if (method.equalsIgnoreCase("PUT")) {
                if (!params.containsKey("id")) { HttpUtil.sendError(ex, 400, "Missing id query param"); return; }
                int id = Integer.parseInt(params.get("id"));
                Map<String, Object> body = Json.parseObj(HttpUtil.readBody(ex));
                List<?> rawIds = (List<?>) body.get("skillIds");
                List<Integer> skillIds = new ArrayList<>();
                if (rawIds != null) for (Object o : rawIds) skillIds.add(((Number) o).intValue());
                String proficiency = (String) body.get("proficiency");
                dao.setSkills(id, skillIds, proficiency);
                HttpUtil.send(ex, 200, Json.obj(Json.map("message", "Skills updated")));
            } else {
                HttpUtil.sendError(ex, 405, "Method not allowed");
            }
        } catch (Exception e) {
            HttpUtil.sendError(ex, 400, e.getMessage());
        }
    }
}
