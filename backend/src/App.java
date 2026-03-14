import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.net.InetSocketAddress;

public class App {
    private static final int PORT = 8080;

    public static void main(String[] args) throws Exception {
        HttpServer server = HttpServer.create(new InetSocketAddress(PORT), 0);
        DataStore store = new DataStore("data");

        server.createContext("/api/users", new ApiHandler(store, ResourceType.USERS));
        server.createContext("/api/posts", new ApiHandler(store, ResourceType.POSTS));
        server.createContext("/api/status", new StatusHandler());
        server.createContext("/", new NotFoundHandler());

        server.setExecutor(null);
        System.out.println("Java API running on http://localhost:" + PORT);
        server.start();
    }

    private static class StatusHandler implements HttpHandler {
        @Override
        public void handle(com.sun.net.httpserver.HttpExchange exchange) throws IOException {
            if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
                HttpUtil.sendJson(exchange, 405, "{\"error\":\"Method Not Allowed\"}");
                return;
            }

            String json = "{\"status\":\"ok\",\"service\":\"java-httpserver\"}";
            HttpUtil.sendJson(exchange, 200, json);
        }
    }

    private static class NotFoundHandler implements HttpHandler {
        @Override
        public void handle(com.sun.net.httpserver.HttpExchange exchange) throws IOException {
            HttpUtil.sendJson(exchange, 404, "{\"error\":\"Not Found\"}");
        }
    }
}
