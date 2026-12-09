package com.placement.handlers;

import com.sun.net.httpserver.*;
import com.placement.dao.*;
import com.placement.util.*;

import java.io.IOException;
import java.util.*;

public class DriveHandler implements HttpHandler {
    private final DriveDAO dao = new DriveDAO();

    @Override
    public void handle(HttpExchange ex) throws IOException {
        if (HttpUtil.handleCors(ex)) return;
        String path = ex.getRequestURI().getPath();
        String method = ex.getRequestMethod();
        try {
            Map<String, String> params = HttpUtil.queryParams(ex);

            
            if (path.matches(".*/drives/\\d+/status$") && method.equalsIgnoreCase("PUT")) {
                String[] segs = path.split("/");
                int id = Integer.parseInt(segs[segs.length - 2]);
                Map<String, Object> body = Json.parseObj(HttpUtil.readBody(ex));
                dao.updateStatus(id, (String) body.get("status"));
                HttpUtil.send(ex, 200, Json.obj(Json.map("message", "Status updated")));
                return;
            }

            if (method.equalsIgnoreCase("GET")) {
                if (params.containsKey("id")) {
                    Map<String, Object> d = dao.getById(Integer.parseInt(params.get("id")));
                    if (d == null) { HttpUtil.sendError(ex, 404, "Drive not found"); return; }
                    HttpUtil.send(ex, 200, Json.obj(d));
                } else {
                    HttpUtil.send(ex, 200, Json.arr(dao.getAll()));
                }
            } else if (method.equalsIgnoreCase("POST")) {
                Map<String, Object> body = Json.parseObj(HttpUtil.readBody(ex));
                int companyId = ((Number) body.get("company_id")).intValue();
                String roleTitle = (String) body.get("role_title");
                String driveDate = (String) body.get("drive_date");
                String location = (String) body.get("location");
                String deadline = (String) body.get("registration_deadline");
                String status = (String) body.getOrDefault("status", "Upcoming");
                int id = dao.create(companyId, roleTitle, driveDate, location, deadline, status);
                HttpUtil.send(ex, 201, Json.obj(Json.map("drive_id", id, "message", "Drive created")));
            } else {
                HttpUtil.sendError(ex, 405, "Method not allowed");
            }
        } catch (Exception e) {
            HttpUtil.sendError(ex, 400, e.getMessage());
        }
    }
}
