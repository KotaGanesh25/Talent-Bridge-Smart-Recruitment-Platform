package com.placement.handlers;

import com.sun.net.httpserver.*;
import com.placement.dao.*;
import com.placement.util.*;

import java.io.IOException;
import java.util.*;

public class CompanyHandler implements HttpHandler {
    private final CompanyDAO dao = new CompanyDAO();
    private final SkillDAO skillDAO = new SkillDAO();

    @Override
    public void handle(HttpExchange ex) throws IOException {
        if (HttpUtil.handleCors(ex)) return;
        String path = ex.getRequestURI().getPath();
        String method = ex.getRequestMethod();
        try {
            Map<String, String> params = HttpUtil.queryParams(ex);

            if (path.endsWith("/eligible") && method.equalsIgnoreCase("GET")) {
                int companyId = Integer.parseInt(params.get("companyId"));
                HttpUtil.send(ex, 200, Json.arr(dao.getEligibleStudents(companyId)));
                return;
            }

            if (method.equalsIgnoreCase("GET")) {
                if (params.containsKey("id")) {
                    Map<String, Object> c = dao.getById(Integer.parseInt(params.get("id")));
                    if (c == null) { HttpUtil.sendError(ex, 404, "Company not found"); return; }
                    HttpUtil.send(ex, 200, Json.obj(c));
                } else {
                    HttpUtil.send(ex, 200, Json.arr(dao.getAll()));
                }
            } else if (method.equalsIgnoreCase("POST")) {
                Map<String, Object> body = Json.parseObj(HttpUtil.readBody(ex));
                String name = (String) body.get("name");
                String description = (String) body.getOrDefault("description", "");
                double minCgpa = ((Number) body.getOrDefault("min_cgpa", 0L)).doubleValue();
                int maxBacklogs = ((Number) body.getOrDefault("max_backlogs", 0L)).intValue();
                String allowedBranches = (String) body.get("allowed_branches");
                double packageLpa = ((Number) body.getOrDefault("package_lpa", 0L)).doubleValue();

                if (name == null || allowedBranches == null) {
                    HttpUtil.sendError(ex, 400, "Missing required fields (name, allowed_branches)");
                    return;
                }
                int id = dao.create(name, description, minCgpa, maxBacklogs, allowedBranches, packageLpa);

                List<?> skillNames = (List<?>) body.get("required_skills");
                if (skillNames != null && !skillNames.isEmpty()) {
                    List<Integer> ids = new ArrayList<>();
                    for (Object sn : skillNames) ids.add(skillDAO.getOrCreate((String) sn));
                    dao.setRequiredSkills(id, ids);
                }
                HttpUtil.send(ex, 201, Json.obj(Json.map("company_id", id, "message", "Company created")));
            } else {
                HttpUtil.sendError(ex, 405, "Method not allowed");
            }
        } catch (Exception e) {
            HttpUtil.sendError(ex, 400, e.getMessage());
        }
    }
}
