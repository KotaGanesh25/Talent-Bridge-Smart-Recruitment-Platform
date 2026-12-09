package com.placement.handlers;

import com.sun.net.httpserver.*;
import com.placement.dao.*;
import com.placement.util.*;

import java.io.IOException;
import java.util.*;

public class SkillHandler implements HttpHandler {
    private final SkillDAO dao = new SkillDAO();

    @Override
    public void handle(HttpExchange ex) throws IOException {
        if (HttpUtil.handleCors(ex)) return;
        String method = ex.getRequestMethod();
        try {
            if (method.equalsIgnoreCase("GET")) {
                HttpUtil.send(ex, 200, Json.arr(dao.getAll()));
            } else if (method.equalsIgnoreCase("POST")) {
                Map<String, Object> body = Json.parseObj(HttpUtil.readBody(ex));
                int id = dao.getOrCreate((String) body.get("skill_name"));
                HttpUtil.send(ex, 201, Json.obj(Json.map("skill_id", id)));
            } else {
                HttpUtil.sendError(ex, 405, "Method not allowed");
            }
        } catch (Exception e) {
            HttpUtil.sendError(ex, 400, e.getMessage());
        }
    }
}
