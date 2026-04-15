import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpExchange;
import java.io.*;
import java.net.InetSocketAddress;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.net.URLDecoder;
import java.util.HashMap;
import java.util.Map;

public class Main {
    public static void main(String[] args) throws Exception {
        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);
        
        // Serve static HTML
        server.createContext("/", new HttpHandler() {
            public void handle(HttpExchange exchange) throws IOException {
                if (exchange.getRequestURI().getPath().equals("/")) {
                    byte[] response = Files.readAllBytes(Paths.get("web/index.html"));
                    exchange.getResponseHeaders().set("Content-Type", "text/html");
                    exchange.sendResponseHeaders(200, response.length);
                    OutputStream os = exchange.getResponseBody();
                    os.write(response);
                    os.close();
                } else {
                    String response = "404 Not Found";
                    exchange.sendResponseHeaders(404, response.length());
                    exchange.getResponseBody().write(response.getBytes());
                    exchange.getResponseBody().close();
                }
            }
        });
        
        // API endpoints
        server.createContext("/api/login", new LoginHandler());
        server.createContext("/api/teacher", new TeacherHandler());
        server.createContext("/api/student", new StudentHandler());
        server.createContext("/api/quiz", new QuizHandler());
        
        server.setExecutor(null);
        System.out.println("Server started on http://localhost:8080");
        server.start();
    }
}

class LoginHandler implements HttpHandler {
    public void handle(HttpExchange exchange) throws IOException {
        if ("POST".equals(exchange.getRequestMethod())) {
            InputStreamReader isr = new InputStreamReader(exchange.getRequestBody());
            BufferedReader br = new BufferedReader(isr);
            String body = br.readLine();
            
            String[] params = body.split("&");
            String username = params[0].split("=")[1];
            String password = params[1].split("=")[1];
            
            String response = Database.login(username, password);
            
            exchange.getResponseHeaders().set("Content-Type", "application/json");
            exchange.sendResponseHeaders(200, response.length());
            OutputStream os = exchange.getResponseBody();
            os.write(response.getBytes());
            os.close();
        }
    }
}