import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpExchange;
import java.net.InetSocketAddress;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Random;

public class Main {

    static int secretNumber;
    static int attempts;
    static int maxAttempts = 5;
    static boolean gameStarted = false;

    public static void main(String[] args) throws IOException {

       int port = Integer.parseInt(System.getenv().getOrDefault("PORT" , "8080"));
       HttpServer server = HttpServer.create(new InetSocketAddress("0.0.0.0", port),0);
        // Start Game API
        server.createContext("/api/start", exchange -> {

            secretNumber = new Random().nextInt(100) + 1;
            attempts = 0;
            gameStarted = true;

            send(exchange,
                    "{\"message\":\"Game started!\",\"attemptsLeft\":5}");
        });

        // Guess API
        server.createContext("/api/guess", exchange -> {

            if (!gameStarted) {
                send(exchange,
                        "{\"message\":\"Please start the game first!\"}");
                return;
            }

            String body = new String(
                    exchange.getRequestBody().readAllBytes());

            int guess = Integer.parseInt(
                    body.replaceAll("[^0-9]", ""));

            attempts++;

            String message;

            if (guess == secretNumber) {
                message = "Correct! You won!";
                gameStarted = false;
            }
            else if (guess > secretNumber) {
                message = "Too high!";
            }
            else {
                message = "Too low!";
            }

            if (attempts >= maxAttempts && guess != secretNumber) {
                message = "Game over! The number was " + secretNumber;
                gameStarted = false;
            }

            int remaining = maxAttempts - attempts;

            String response = "{\"message\":\"" + message
                    + "\",\"attemptsLeft\":" + remaining + "}";

            send(exchange, response);
        });

        // Frontend files
        server.createContext("/", exchange -> {

            String requestPath = exchange.getRequestURI().getPath();

            if (requestPath.equals("/")) {
                requestPath = "/index.html";
            }

            Path file = Path.of("." + requestPath).normalize();

            if (Files.exists(file) && !Files.isDirectory(file)) {

                byte[] data = Files.readAllBytes(file);

                String contentType = "text/plain";

                if (requestPath.endsWith(".html")) {
                    contentType = "text/html";
                }
                else if (requestPath.endsWith(".css")) {
                    contentType = "text/css";
                }
                else if (requestPath.endsWith(".js")) {
                    contentType = "application/javascript";
                }

                exchange.getResponseHeaders()
                        .set("Content-Type", contentType);

                exchange.sendResponseHeaders(200, data.length);
                exchange.getResponseBody().write(data);
                exchange.close();

            } else {
                send(exchange, "{\"message\":\"File not found\"}");
            }
        });

        server.start();

        System.out.println("Server started successfully!");
        System.out.println("Server running on port 8080");
    }

    static void send(HttpExchange exchange, String response)
            throws IOException {

        exchange.getResponseHeaders()
                .set("Content-Type", "application/json");

        byte[] data = response.getBytes();

        exchange.sendResponseHeaders(200, data.length);
        exchange.getResponseBody().write(data);
        exchange.close();
    }
}