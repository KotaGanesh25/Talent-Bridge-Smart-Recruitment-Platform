package com.placement.handlers;

import com.sun.net.httpserver.*;
import com.placement.dao.*;
import com.placement.util.*;

import java.io.IOException;
import java.util.*;

public class AnalyticsHandler implements HttpHandler {
    private final AnalyticsDAO dao = new AnalyticsDAO();

    @Override
    public void handle(HttpExchange ex) throws IOException {
        if (HttpUtil.handleCors(ex)) return;
        try {
            Map<String, Object> result = new LinkedHashMap<>();
            result.put("overview", dao.overview());
            result.put("company_wise", dao.companyWise());
            result.put("branch_wise", dao.branchWise());
            HttpUtil.send(ex, 200, Json.obj(result));
        } catch (Exception e) {
            HttpUtil.sendError(ex, 400, e.getMessage());
        }
    }
}
