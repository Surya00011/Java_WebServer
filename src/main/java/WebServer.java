import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;

import java.io.*;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Date;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

public class WebServer {
    private final int PORT;
    private final String CONTEXT_PATH;

    public WebServer(int PORT,String CONTEXT_PATH){
        this.PORT=PORT;
        this.CONTEXT_PATH=CONTEXT_PATH;
    }

    public void createServer() throws Exception {
        HttpServer server = HttpServer.create(new InetSocketAddress(PORT), 0);
        server.createContext(CONTEXT_PATH, new CustomHttpHandler());
        int THREAD_POOL_SIZE = 5;
        Executor executor = Executors.newFixedThreadPool(THREAD_POOL_SIZE);
        server.setExecutor(executor);
        server.start();
        System.out.println("Server started on port " + PORT);
    }

    private class CustomHttpHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            String path = exchange.getRequestURI().getPath();
            String httpMethod = exchange.getRequestMethod();
            if ("GET".equals(httpMethod) && CONTEXT_PATH.equals(path)) {
                String response = "Hello Server listening on port number: " + PORT +
                        " Request Server at: " + new Date();
                String threadName = "This request is served by thread: " + Thread.currentThread().getName();
                String fullResponse = response + "\n" + threadName;
                byte[] bytes = fullResponse.getBytes(StandardCharsets.UTF_8);
                exchange.getResponseHeaders().set("Content-Type", "text/plain; charset=UTF-8");
                exchange.sendResponseHeaders(HttpStatusCode.OK.getCode(), bytes.length);
                try (OutputStream os = exchange.getResponseBody()) {
                    os.write(bytes);
                    os.flush();
                }
            } else if ("GET".equals(httpMethod) && "/hello".equals(path)) {
                String response = "Welcome to java WebServer";
                exchange.getResponseHeaders().set("Content-Type", "text/plain; charset=UTF-8");
                exchange.sendResponseHeaders(HttpStatusCode.OK.getCode(),response.length());
                try(OutputStream os = exchange.getResponseBody()){
                    os.write(response.getBytes(StandardCharsets.UTF_8));
                    os.flush();
                }
            } else if ("POST".equalsIgnoreCase(httpMethod) && "/hello".equals(path)) {
                String response = "Bye";
                exchange.getResponseHeaders().set("Content-Type", "text/plain; charset=UTF-8");
                exchange.sendResponseHeaders(HttpStatusCode.OK.getCode(), response.length());
                try (OutputStream os = exchange.getResponseBody()) {
                    os.write(response.getBytes(StandardCharsets.UTF_8));
                    os.flush();
                }
            }else if ("POST".equalsIgnoreCase(httpMethod) && path.startsWith("/hello/")) {
                String name = path.substring("/hello/".length());

                if (name.isEmpty()) {
                    name = "Guest";
                }

                String response = "Hi, " + name;
                exchange.getResponseHeaders().set("Content-Type", "text/plain; charset=UTF-8");
                exchange.sendResponseHeaders(HttpStatusCode.OK.getCode(), response.length());

                try (OutputStream os = exchange.getResponseBody()) {
                    os.write(response.getBytes(StandardCharsets.UTF_8));
                    os.flush();
                }
            } else {
                InputStream isr = getClass().getClassLoader().getResourceAsStream("error.html");
                byte[] responseBytes = isr.readAllBytes();
                exchange.getResponseHeaders().set("Content-Type", "text/html; charset=UTF-8");
                exchange.sendResponseHeaders(HttpStatusCode.NOT_FOUND.getCode(), responseBytes.length);
                try (OutputStream os = exchange.getResponseBody()) {
                    os.write(responseBytes);
                    os.flush();
                }
            }
        }
    }
}
