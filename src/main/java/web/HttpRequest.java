package web;

import java.io.BufferedReader;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public class HttpRequest {

    private String method;
    private String path;
    private String version;
    private Map<String, String> headers;
    private Map<String, String> queryParams;
    private String body;

    public static HttpRequest parse(BufferedReader reader) throws IOException {
        HttpRequest request = new HttpRequest();

        String requestLine = reader.readLine();

        if (requestLine == null) {
            throw new IOException("Empty request");
        }

        String[] parts = requestLine.split(" ");
        request.method = parts[0];
        request.version = parts[2];

        //Parse query params
        String fullPath = parts[1];
        int index = fullPath.indexOf('?');
        if (index != -1) {
            request.path = fullPath.substring(0, index);
            request.queryParams = parseQueryString(fullPath.substring(index + 1))
            ;
        } else {
            request.path = fullPath;
            request.queryParams = new HashMap<>();
        }

        //Parse headers
        request.headers = new HashMap<>();
        String line;
        while ((line = reader.readLine()) != null && !line.isEmpty()) {
            int colIndex = line.indexOf(":");
            if (colIndex != -1) {
                String key = line.substring(0, colIndex);
                String value = line.substring(colIndex + 1).trim();
                request.headers.put(key, value);
            }
        }

        //Parse body (POST/PUT)
        if (request.headers.containsKey("Content-Length")) {
            int contentLength = Integer.parseInt(request.headers.get("Content-Length"));
            char[] buffer = new char[contentLength];
            reader.read(buffer, 0, contentLength);
            request.body = new String(buffer);
        }

        return request;
    }

    private static Map<String, String> parseQueryString(String query) {
        Map<String, String> params = new HashMap<>();
        if (query == null || query.isEmpty())
            return params;

        for (String pair : query.split("&")) {
            int equalsIndex = pair.indexOf("=");
            if (equalsIndex != -1) {
                String key = pair.substring(0, equalsIndex);
                String value = pair.substring(equalsIndex + 1);
                params.put(key, value);
            } else {
                params.put(pair, "");
            }
        }

        return params;
    }

    //Getter
    public String getMethod() {
        return method;
    }

    public String getHeader() {
        return headers.toString();
    }

    public String getPath() {
        return path;
    }

    public String getVersion() {
        return version;
    }

    public String getQueryParams() {
        return queryParams.toString();
    }

    public String getBody() {
        return body;
    }

}
