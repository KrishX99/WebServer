package web;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketTimeoutException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class WebServerApplication {

    private final int port;
    private final Router router;
    private final ExecutorService executorService;

    public WebServerApplication(int port, int threadPoolSize) {
        this.port = port;
        this.router = new Router();
        this.executorService = Executors.newFixedThreadPool(threadPoolSize);
    }

    public Router getRouter() {
        return router;
    }

    public void start() throws IOException {
        try (ServerSocket serverSocket = new ServerSocket(port)) {
            System.out.println("Multithreaded server started on port " + port);
            while (true) {
                Socket clientSocket = serverSocket.accept();
                System.out.println("Client connected: " + clientSocket.getInetAddress().getHostAddress());
                executorService.submit(() -> handleClient(clientSocket));
            }
        } finally {
            executorService.shutdown();
        }
    }

    private void handleClient(Socket socket) {

        try (socket) {
            socket.setSoTimeout(5000);
            BufferedReader reader = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            HttpRequest request = HttpRequest.parse(reader);
            System.out.println(request.getMethod() + " " + request.getPath());

            HttpResponse response = router.route(request);
            response.writeTo(socket.getOutputStream());
        } catch (SocketTimeoutException socketTimeoutException) {
            System.out.println("Client timed out");
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public static void main(String[] args) throws IOException {
        WebServerApplication server = new WebServerApplication(8080, 5);

        server.getRouter().get("/", req -> HttpResponse.ok("<h1>Home Page</h1>"));
        server.getRouter().get("/about", req -> HttpResponse.ok("<h1>About</h1>"));
        server.getRouter().get("/api/time", req -> {
            HttpResponse response = new HttpResponse(200, "OK");
            response.setHeader("Content-Type", "application/json");
            response.setBody("{\"time\":\"" + System.currentTimeMillis() + "\"}");
            return response;
        });
        server.getRouter().setStaticFilesDirectory("public");

        server.start();
    }

}
