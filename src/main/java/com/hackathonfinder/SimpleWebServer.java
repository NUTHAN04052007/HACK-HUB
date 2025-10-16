package com.hackathonfinder;

import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpExchange;

import java.io.*;
import java.net.InetSocketAddress;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Simple HTTP server to serve the HackHub web interface
 * This is a lightweight alternative to Spring Boot for demonstration purposes
 */
public class SimpleWebServer {
    private static final int PORT = 8080;
    private static final String STATIC_DIR = "src/main/resources/static";
    private static final String TEMPLATES_DIR = "src/main/resources/templates";

    public static void main(String[] args) throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(PORT), 0);
        
        // Serve static files (CSS, JS)
        server.createContext("/css", new StaticFileHandler("css"));
        server.createContext("/js", new StaticFileHandler("js"));
        
        // Serve HTML pages
        server.createContext("/", new PageHandler());
        server.createContext("/login", new PageHandler());
        server.createContext("/register", new PageHandler());
        server.createContext("/dashboard", new PageHandler());
        server.createContext("/hackathons", new PageHandler());
        
        // API endpoints (simplified)
        server.createContext("/api/hackathons", new ApiHandler());
        server.createContext("/api/users", new ApiHandler());
        
        server.setExecutor(null);
        server.start();
        
        System.out.println("=== HackHub Web Server Started ===");
        System.out.println("Server running on: http://localhost:" + PORT);
        System.out.println("Open your browser and navigate to: http://localhost:" + PORT);
        System.out.println("Press Ctrl+C to stop the server");
    }
    
    static class StaticFileHandler implements HttpHandler {
        private final String subDir;
        
        public StaticFileHandler(String subDir) {
            this.subDir = subDir;
        }
        
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            String path = exchange.getRequestURI().getPath();
            String fileName = path.substring(path.lastIndexOf('/') + 1);
            Path filePath = Paths.get(STATIC_DIR, subDir, fileName);
            
            if (Files.exists(filePath)) {
                byte[] content = Files.readAllBytes(filePath);
                String contentType = getContentType(fileName);
                
                exchange.getResponseHeaders().set("Content-Type", contentType);
                exchange.sendResponseHeaders(200, content.length);
                
                try (OutputStream os = exchange.getResponseBody()) {
                    os.write(content);
                }
            } else {
                String response = "File not found: " + fileName;
                exchange.sendResponseHeaders(404, response.length());
                try (OutputStream os = exchange.getResponseBody()) {
                    os.write(response.getBytes());
                }
            }
        }
        
        private String getContentType(String fileName) {
            if (fileName.endsWith(".css")) return "text/css";
            if (fileName.endsWith(".js")) return "application/javascript";
            return "text/plain";
        }
    }
    
    static class PageHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            String path = exchange.getRequestURI().getPath();
            String htmlFile;
            
            switch (path) {
                case "/":
                    htmlFile = "index.html";
                    break;
                case "/login":
                    htmlFile = "login.html";
                    break;
                case "/register":
                    htmlFile = "register.html";
                    break;
                case "/dashboard":
                    htmlFile = "dashboard.html";
                    break;
                case "/hackathons":
                    htmlFile = "hackathons.html";
                    break;
                default:
                    htmlFile = "index.html";
                    break;
            }
            
            Path filePath = Paths.get(TEMPLATES_DIR, htmlFile);
            
            if (Files.exists(filePath)) {
                byte[] content = Files.readAllBytes(filePath);
                
                exchange.getResponseHeaders().set("Content-Type", "text/html");
                exchange.sendResponseHeaders(200, content.length);
                
                try (OutputStream os = exchange.getResponseBody()) {
                    os.write(content);
                }
            } else {
                String response = "Page not found: " + htmlFile;
                exchange.sendResponseHeaders(404, response.length());
                try (OutputStream os = exchange.getResponseBody()) {
                    os.write(response.getBytes());
                }
            }
        }
    }
    
    static class ApiHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            String path = exchange.getRequestURI().getPath();
            String response;
            
            if (path.contains("/hackathons")) {
                response = """
                    [
                        {
                            "id": 1,
                            "name": "AI Innovation Challenge",
                            "description": "Build the next generation of AI applications",
                            "startDate": "2024-03-15",
                            "endDate": "2024-03-17",
                            "location": "San Francisco, CA",
                            "maxParticipants": 100,
                            "currentParticipants": 45,
                            "prizes": ["$10,000", "$5,000", "$2,500"],
                            "status": "UPCOMING"
                        },
                        {
                            "id": 2,
                            "name": "Green Tech Hackathon",
                            "description": "Sustainable technology solutions for the future",
                            "startDate": "2024-04-01",
                            "endDate": "2024-04-03",
                            "location": "Austin, TX",
                            "maxParticipants": 150,
                            "currentParticipants": 78,
                            "prizes": ["$15,000", "$7,500", "$3,000"],
                            "status": "UPCOMING"
                        },
                        {
                            "id": 3,
                            "name": "FinTech Revolution",
                            "description": "Revolutionize financial services with technology",
                            "startDate": "2024-05-10",
                            "endDate": "2024-05-12",
                            "location": "New York, NY",
                            "maxParticipants": 200,
                            "currentParticipants": 123,
                            "prizes": ["$20,000", "$10,000", "$5,000"],
                            "status": "UPCOMING"
                        }
                    ]
                    """;
            } else if (path.contains("/users")) {
                response = """
                    {
                        "id": 1,
                        "name": "Demo User",
                        "email": "demo@hackhub.com",
                        "registeredHackathons": [1, 2],
                        "completedHackathons": 3,
                        "totalPoints": 1250
                    }
                    """;
            } else {
                response = "{\"error\": \"API endpoint not found\"}";
            }
            
            exchange.getResponseHeaders().set("Content-Type", "application/json");
            exchange.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
            exchange.sendResponseHeaders(200, response.length());
            
            try (OutputStream os = exchange.getResponseBody()) {
                os.write(response.getBytes());
            }
        }
    }
}