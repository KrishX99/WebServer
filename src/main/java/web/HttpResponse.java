package web;

import java.io.IOException;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

public class HttpResponse {

    private final int statusCode;
    private final String statusMessage;
    private final Map<String, String> headers;
    private byte[] body;

    private static final String CONTENT_TYPE_HEADER = "Content-Type";

    public HttpResponse(int statusCode, String statusMessage) {
        this.statusCode = statusCode;
        this.statusMessage = statusMessage;
        this.headers = new HashMap<>();
        this.body = new byte[0];
    }

    public void setHeader(String key, String value) {
        headers.put(key, value);
    }

    public void setBody(String content) {
        this.body = content.getBytes(StandardCharsets.UTF_8);
        setHeader("Content-Length", String.valueOf(body.length));
    }

    public void setBody(byte[] content) {
        this.body = content;
        setHeader("Content-Length", String.valueOf(body.length));
    }

    public void writeTo(OutputStream out) throws IOException {
        PrintWriter writer = new PrintWriter(new OutputStreamWriter(out, StandardCharsets.UTF_8));

        // Status line
        writer.print("HTTP/1.1 " + statusCode + " " + statusMessage + "\r\n");

        // Headers
        for (Map.Entry<String, String> header : headers.entrySet()) {
            writer.print(header.getKey() + ": " + header.getValue() + "\r\n");
        }
        writer.print("\r\n");
        writer.flush();

        // Body
        out.write(body);
        out.flush();
    }

    // Factory methods for common responses
    public static HttpResponse ok(String body) {
        HttpResponse response = new HttpResponse(200, "OK");
        response.setHeader(CONTENT_TYPE_HEADER, "text/html; charset=utf-8");
        response.setBody(body);
        return response;
    }

    public static HttpResponse notFound() {
        HttpResponse response = new HttpResponse(404, "Not Found");
        response.setHeader(CONTENT_TYPE_HEADER, "text/plain");
        response.setBody("404 - Not Found");
        return response;
    }

    public static HttpResponse internalError(String message) {
        HttpResponse response = new HttpResponse(500, "Internal Server Error");
        response.setHeader(CONTENT_TYPE_HEADER, "text/plain");
        response.setBody("500 - Internal Server Error: " + message);
        return response;
    }

}
