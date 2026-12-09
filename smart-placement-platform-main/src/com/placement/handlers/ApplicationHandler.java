package com.placement.handlers;

import com.sun.net.httpserver.*;
import com.placement.dao.*;
import com.placement.util.*;

import java.io.IOException;
import java.util.*;

public class ApplicationHandler implements HttpHandler {
    private final ApplicationDAO dao = new ApplicationDAO();

    @Override
    public void handle(HttpExchange ex) throws IOException {
        if (HttpUtil.handleCors(ex)) return;
        String path = ex.getRequestURI().getPath();
        String method = ex.getRequestMethod();
        try {
            Map<String, String> params = HttpUtil.queryParams(ex);

            
            if (path.matches(".*/applications/\\d+$") && method.equalsIgnoreCase("PUT")) {
                String[] segs = path.split("/");
                int id = Integer.parseInt(segs[segs.length - 1]);
                Map<String, Object> body = Json.parseObj(HttpUtil.readBody(ex));
                String stage = (String) body.get("stage");
                String remarks = (String) body.getOrDefault("remarks", "");
                dao.updateStage(id, stage, remarks);
                HttpUtil.send(ex, 200, Json.obj(Json.map("message", "Application updated")));
                return;
            }

            if (method.equalsIgnoreCase("GET")) {
                if (params.containsKey("studentId")) {
                    HttpUtil.send(ex, 200, Json.arr(dao.getByStudent(Integer.parseInt(params.get("studentId")))));
                } else if (params.containsKey("driveId")) {
                    HttpUtil.send(ex, 200, Json.arr(dao.getByDrive(Integer.parseInt(params.get("driveId")))));
                } else {
                    HttpUtil.sendError(ex, 400, "Provide studentId or driveId query param");
                }
            } else if (method.equalsIgnoreCase("POST")) {
                Map<String, Object> body = Json.parseObj(HttpUtil.readBody(ex));
                int studentId = ((Number) body.get("student_id")).intValue();
                int driveId = ((Number) body.get("drive_id")).intValue();
                int id = dao.apply(studentId, driveId);
                HttpUtil.send(ex, 201, Json.obj(Json.map("application_id", id, "message", "Applied successfully")));
            } else {
                HttpUtil.sendError(ex, 405, "Method not allowed");
            }
        } catch (Exception e) {
            HttpUtil.sendError(ex, 400, e.getMessage());
        }
    }
}
