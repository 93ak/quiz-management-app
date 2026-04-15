import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.URLDecoder;
import java.util.HashMap;
import java.util.Map;

public class StudentHandler implements HttpHandler {
    
    @Override
    public void handle(HttpExchange exchange) throws IOException {
        String path = exchange.getRequestURI().getPath();
        
        if ("GET".equals(exchange.getRequestMethod())) {
            if (path.equals("/api/student/quizzes")) {
                String response = Database.getAllQuizzes();
                sendResponse(exchange, response);
            }
        } else if ("POST".equals(exchange.getRequestMethod())) {
            Map<String, String> params = parseFormData(exchange);
            
            if (path.equals("/api/student/submitscore")) {
                int studentId = Integer.parseInt(params.get("studentId"));
                int quizId = Integer.parseInt(params.get("quizId"));
                int score = Integer.parseInt(params.get("score"));
                int total = Integer.parseInt(params.get("total"));
                
                String response = Database.submitScore(studentId, quizId, score, total);
                sendResponse(exchange, response);
            }
        }
    }
    
    private Map<String, String> parseFormData(HttpExchange exchange) throws IOException {
        InputStreamReader isr = new InputStreamReader(exchange.getRequestBody());
        BufferedReader br = new BufferedReader(isr);
        String body = br.readLine();
        
        Map<String, String> params = new HashMap<>();
        if (body != null) {
            for (String param : body.split("&")) {
                String[] pair = param.split("=");
                if (pair.length == 2) {
                    params.put(pair[0], URLDecoder.decode(pair[1], "UTF-8"));
                }
            }
        }
        return params;
    }
    
    private void sendResponse(HttpExchange exchange, String response) throws IOException {
        exchange.getResponseHeaders().set("Content-Type", "application/json");
        exchange.sendResponseHeaders(200, response.length());
        OutputStream os = exchange.getResponseBody();
        os.write(response.getBytes());
        os.close();
    }
}