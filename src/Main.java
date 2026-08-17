import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class Main {
    private static final List<Integer> gameSequence = new ArrayList<>();
    private static final Random random = new Random();
    private static int highScore = 0; // High Score Variable

    public static void main(String[] args) throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);

        server.createContext("/", new StaticFileHandler());
        server.createContext("/api/reset", new ResetHandler());
        server.createContext("/api/next", new NextRoundHandler());

        server.setExecutor(null);
        System.out.println("==================================================");
        System.out.println("NeuroFlash Server Started: http://localhost:8080");
        System.out.println("==================================================");
        server.start();
    }

    // API: Reset Game Sequence & Send High Score
    static class ResetHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            gameSequence.clear();
            String response = "{\"status\":\"reset\", \"highScore\":" + highScore + "}";
            sendJsonResponse(exchange, response);
        }
    }

    // API: Generate Next Color & Update High Score
    static class NextRoundHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            int nextColor = random.nextInt(4);
            gameSequence.add(nextColor);

            int currentScore = gameSequence.size() - 1;
            if (currentScore > highScore) {
                highScore = currentScore;
            }

            StringBuilder json = new StringBuilder("{\"sequence\":[");
            for (int i = 0; i < gameSequence.size(); i++) {
                json.append(gameSequence.get(i));
                if (i < gameSequence.size() - 1) json.append(",");
            }
            json.append("], \"highScore\":" + highScore + "}");

            sendJsonResponse(exchange, json.toString());
        }
    }

    private static void sendJsonResponse(HttpExchange exchange, String json) throws IOException {
        exchange.getResponseHeaders().set("Content-Type", "application/json");
        exchange.sendResponseHeaders(200, json.getBytes().length);
        OutputStream os = exchange.getResponseBody();
        os.write(json.getBytes());
        os.close();
    }

    // Static Web File Handler
    static class StaticFileHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            String path = exchange.getRequestURI().getPath();
            if (path.equals("/")) path = "/index.html";

            File file = new File("web" + path);

            if (!file.exists()) {
                String response = "404 Not Found";
                exchange.sendResponseHeaders(404, response.length());
                OutputStream os = exchange.getResponseBody();
                os.write(response.getBytes());
                os.close();
                return;
            }

            String contentType = "text/html";
            if (path.endsWith(".css")) contentType = "text/css";
            else if (path.endsWith(".js")) contentType = "application/javascript";

            exchange.getResponseHeaders().set("Content-Type", contentType);
            exchange.sendResponseHeaders(200, file.length());

            FileInputStream fis = new FileInputStream(file);
            OutputStream os = exchange.getResponseBody();
            byte[] buffer = new byte[1024];
            int count;
            while ((count = fis.read(buffer)) >= 0) {
                os.write(buffer, 0, count);
            }
            fis.close();
            os.close();
        }
    }
}