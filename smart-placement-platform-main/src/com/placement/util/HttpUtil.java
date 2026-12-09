package com.placement.util;

import com.sun.net.httpserver.HttpExchange;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

public class HttpUtil {

    public static String readBody(HttpExchange ex) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        InputStream is = ex.getRequestBody();
        byte[] buf = new byte[4096];
        int n;
        while ((n = is.read(buf)) != -1) out.write(buf, 0, n);
        return out.toString("UTF-8");
    }

    public static void send(HttpExchange ex, int status, String body) throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
        addCors(ex);
        ex.sendResponseHeaders(status, bytes.length);
        OutputStream os = ex.getResponseBody();
        os.write(bytes);
        os.close();
    }

    public static void sendError(HttpExchange ex, int status, String message) throws IOException {
        send(ex, status, Json.obj(Json.map("error", message == null ? "Unexpected error" : message)));
    }

    public static Map<String, String> queryParams(HttpExchange ex) {
        Map<String, String> params = new HashMap<>();
        String q = ex.getRequestURI().getQuery();
        if (q == null) return params;
        for (String pair : q.split("&")) {
            String[] kv = pair.split("=", 2);
            try {
                String key = java.net.URLDecoder.decode(kv[0], "UTF-8");
                String value = kv.length > 1 ? java.net.URLDecoder.decode(kv[1], "UTF-8") : "";
                params.put(key, value);
            } catch (Exception ignored) { }
        }
        return params;
    }

    /** Returns true if this request was an OPTIONS pre-flight and has already been handled. */
    public static boolean handleCors(HttpExchange ex) throws IOException {
        addCors(ex);
        if (ex.getRequestMethod().equalsIgnoreCase("OPTIONS")) {
            ex.sendResponseHeaders(204, -1);
            return true;
        }
        return false;
    }

    private static void addCors(HttpExchange ex) {
        ex.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
        ex.getResponseHeaders().set("Access-Control-Allow-Methods", "GET,POST,PUT,DELETE,OPTIONS");
        ex.getResponseHeaders().set("Access-Control-Allow-Headers", "Content-Type");
    }
}
