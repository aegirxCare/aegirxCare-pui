import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;

public class aegirxCarePUI {
    private static final String SERVICE = "pui";
    private static final String API_PATH = "/api/pui";

    public static void main(String[] args) throws IOException {
        int port = Integer.parseInt(System.getenv().getOrDefault("PORT", "8080"));
        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);
        server.createContext("/", aegirxCarePUI::handleRequest);
        server.start();
    }

    private static void handleRequest(HttpExchange exchange) throws IOException {
        String path = exchange.getRequestURI().getPath();
        boolean health = path.equals("/health") || path.equals(API_PATH + "/health");
        boolean serviceRoot = path.equals("/") || path.equals(API_PATH) || path.equals(API_PATH + "/");

        if (!health && !serviceRoot) {
            sendResponse(exchange, 404, "{\"error\":\"Not found\"}");
        } else if (!exchange.getRequestMethod().equals("GET")) {
            exchange.getResponseHeaders().set("Allow", "GET");
            sendResponse(exchange, 405, "{\"error\":\"Method not allowed\"}");
        } else if (health) {
            sendResponse(exchange, 200, "{\"status\":\"UP\",\"service\":\"" + SERVICE + "\"}");
        } else {
            sendResponse(exchange, 200, "{\"service\":\"" + SERVICE + "\",\"status\":\"ready\"}");
        }
    }

    private static void sendResponse(HttpExchange exchange, int status, String body) throws IOException {
        byte[] response = body.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
        exchange.sendResponseHeaders(status, response.length);
        try {
            exchange.getResponseBody().write(response);
        } finally {
            exchange.close();
        }
    }
}
