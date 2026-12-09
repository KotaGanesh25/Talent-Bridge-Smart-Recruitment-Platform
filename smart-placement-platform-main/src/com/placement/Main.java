package com.placement;

import com.sun.net.httpserver.HttpServer;
import com.placement.handlers.*;

import java.net.InetSocketAddress;
import java.util.concurrent.Executors;

public class Main {
    public static void main(String[] args) throws Exception {
        int port = 8080;
        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);

        // ---- REST API routes ----
        server.createContext("/api/auth", new AuthHandler());
        server.createContext("/api/students", new StudentHandler());
        server.createContext("/api/companies", new CompanyHandler());
        server.createContext("/api/skills", new SkillHandler());
        server.createContext("/api/drives", new DriveHandler());
        server.createContext("/api/applications", new ApplicationHandler());
        server.createContext("/api/analytics", new AnalyticsHandler());

        // ---- Static frontend (HTML/CSS/JS) ----
        server.createContext("/", new StaticFileHandler("web"));

        server.setExecutor(Executors.newFixedThreadPool(12));
        server.start();

        System.out.println("=====================================================");
        System.out.println(" Smart Student Placement & Recruitment Platform");
        System.out.println(" Server running at: http://localhost:" + port);
        System.out.println("=====================================================");
    }
}
