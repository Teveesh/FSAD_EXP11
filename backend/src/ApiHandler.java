import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.IOException;

public class ApiHandler implements HttpHandler {
    private final DataStore store;
    private final ResourceType type;

    public ApiHandler(DataStore store, ResourceType type) {
        this.store = store;
        this.type = type;
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        if ("OPTIONS".equalsIgnoreCase(exchange.getRequestMethod())) {
            HttpUtil.sendNoContent(exchange);
            return;
        }

        String path = exchange.getRequestURI().getPath();
        String base = type == ResourceType.USERS ? "/api/users" : "/api/posts";

        if (path.equals(base) || path.equals(base + "/")) {
            handleCollection(exchange);
            return;
        }

        if (path.startsWith(base + "/")) {
            String tail = path.substring((base + "/").length());
            String idPart = tail.split("/")[0];
            int id = parseId(idPart);
            if (id <= 0) {
                HttpUtil.sendJson(exchange, 400, "{\"error\":\"Invalid id\"}");
                return;
            }
            handleItem(exchange, id);
            return;
        }

        HttpUtil.sendJson(exchange, 404, "{\"error\":\"Not Found\"}");
    }

    private void handleCollection(HttpExchange exchange) throws IOException {
        String method = exchange.getRequestMethod().toUpperCase();
        switch (method) {
            case "GET":
                HttpUtil.sendJson(exchange, 200, store.getCollectionJson(type));
                break;
            case "POST":
                String body = HttpUtil.readBody(exchange);
                if (body == null || body.isBlank()) {
                    HttpUtil.sendJson(exchange, 400, "{\"error\":\"Empty body\"}");
                    return;
                }
                String created = store.createItem(type, body);
                if (created == null) {
                    HttpUtil.sendJson(exchange, 400, "{\"error\":\"Invalid payload or duplicate id\"}");
                    return;
                }
                HttpUtil.sendJson(exchange, 201, created);
                break;
            default:
                HttpUtil.sendJson(exchange, 405, "{\"error\":\"Method Not Allowed\"}");
                break;
        }
    }

    private void handleItem(HttpExchange exchange, int id) throws IOException {
        String method = exchange.getRequestMethod().toUpperCase();
        switch (method) {
            case "GET":
                String item = store.getItemJson(type, id);
                if (item == null) {
                    HttpUtil.sendJson(exchange, 404, "{\"error\":\"Not Found\"}");
                    return;
                }
                HttpUtil.sendJson(exchange, 200, item);
                break;
            case "PUT":
                String body = HttpUtil.readBody(exchange);
                if (body == null || body.isBlank()) {
                    HttpUtil.sendJson(exchange, 400, "{\"error\":\"Empty body\"}");
                    return;
                }
                String updated = store.updateItem(type, id, body);
                if (updated == null) {
                    HttpUtil.sendJson(exchange, 404, "{\"error\":\"Not Found or invalid payload\"}");
                    return;
                }
                HttpUtil.sendJson(exchange, 200, updated);
                break;
            case "DELETE":
                if (store.deleteItem(type, id)) {
                    HttpUtil.sendNoContent(exchange);
                } else {
                    HttpUtil.sendJson(exchange, 404, "{\"error\":\"Not Found\"}");
                }
                break;
            default:
                HttpUtil.sendJson(exchange, 405, "{\"error\":\"Method Not Allowed\"}");
                break;
        }
    }

    private int parseId(String value) {
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException ex) {
            return -1;
        }
    }
}
