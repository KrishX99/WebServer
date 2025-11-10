package web;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.HashMap;
import java.util.Map;

public class Router {

    private final Map<String, Map<String, RequestHandler>> routes;
    private String staticFileDirectory;
    private static final String[] METHODS = {"GET", "POST", "PUT", "DELETE", "PATCH", "HEAD", "OPTIONS", "TRACE"};

    public Router() {
        this.routes = new HashMap<>();
        for (String method : METHODS) {
            routes.put(method, new HashMap<>());
        }
    }

    public void get(String path, RequestHandler handler) {
        routes.get("GET").put(path, handler);
    }

    public void post(String path, RequestHandler handler) {
        routes.get("POST").put(path, handler);
    }

    public void setStaticFilesDirectory(String directory) {
        this.staticFileDirectory = directory;
    }

    public HttpResponse route(HttpRequest request) {
        Map<String, RequestHandler> methodRoutes = routes.get(request.getMethod());
        if (methodRoutes != null) {
            RequestHandler handler = methodRoutes.get(request.getPath());
            if (handler != null) {
                try {
                    return handler.handle(request);
                } catch (Exception e) {
                    return HttpResponse.internalError(e.getMessage());
                }
            }

        }

        //Serve static file
        if (staticFileDirectory != null && request.getMethod().equals("GET")) {
            HttpResponse fileResponse = serveStaticFile(request.getPath());
            if (fileResponse != null) {
                return fileResponse;
            }
        }

        return HttpResponse.notFound();
    }

    private HttpResponse serveStaticFile(String path) {
        // Security: prevent directory traversal
        if (path.contains("..")) {
            return null;
        }

        // Default to index.html for directory requests
        if (path.endsWith("/")) {
            path += "index.html";
        }

        File file = new File(staticFileDirectory, path);
        if (!file.exists() || !file.isFile()) {
            return null;
        }

        try {
            byte[] content = Files.readAllBytes(file.toPath());
            HttpResponse response = new HttpResponse(200, "OK");
            response.setHeader("Content-Type", getMimeType(file.getName()));
            response.setBody(content);
            return response;
        } catch (IOException e) {
            return HttpResponse.internalError("Failed to read file");
        }
    }

    private String getMimeType(String filename) {
        String extension = filename.substring(filename.lastIndexOf('.') + 1).toLowerCase();
        return switch (extension) {
            case "html", "htm" -> "text/html";
            case "css" -> "text/css";
            case "js" -> "application/javascript";
            case "json" -> "application/json";
            case "png" -> "image/png";
            case "jpg", "jpeg" -> "image/jpeg";
            case "gif" -> "image/gif";
            case "svg" -> "image/svg+xml";
            case "txt" -> "text/plain";
            default -> "application/octet-stream";
        };
    }

}
