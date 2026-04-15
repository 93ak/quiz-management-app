import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import java.io.*;
import java.net.URLDecoder;
import java.util.HashMap;
import java.util.Map;

public class TeacherHandler implements HttpHandler {
    public void handle(HttpExchange exchange) throws IOException {
        String path = exchange.getRequestURI().getPath();
        String query = exchange.getRequestURI().getQuery();
        
        if ("GET".equals(exchange.getRequestMethod())) {
            if (path.equals("/api/teacher/quizzes")) {
                int teacherId = Integer.parseInt(getQueryParam(query, "teacherId"));
                String response = Database.getTeacherQuizzes(teacherId);
                sendResponse(exchange, response);
            } else if (path.equals("/api/teacher/topscores")) {
                int quizId = Integer.parseInt(getQueryParam(query, "quizId"));
                String response = Database.getTopScores(quizId);
                sendResponse(exchange, response);
            }
        } else if ("POST".equals(exchange.getRequestMethod())) {
            Map<String, String> params = parseFormData(exchange);
            
            if (path.equals("/api/teacher/createquiz")) {
                int teacherId = Integer.parseInt(params.get("teacherId"));
                String title = params.get("title");
                String response = Database.createQuiz(teacherId, title);
                sendResponse(exchange, response);
            } else if (path.equals("/api/teacher/addquestion")) {
                int quizId = Integer.parseInt(params.get("quizId"));
                String questionText = params.get("question");
                String optA = params.get("optionA");
                String optB = params.get("optionB");
                String optC = params.get("optionC");
                String optD = params.get("optionD");
                String correct = params.get("correct");
                int timer = Integer.parseInt(params.get("timer"));
                
                String response = Database.addQuestion(quizId, questionText, optA, optB, optC, optD, correct, timer);
                sendResponse(exchange, response);
            }
        }
    }
    
    private String getQueryParam(String query, String key) {
        if (query == null) return null;
        for (String param : query.split("&")) {
            String[] pair = param.split("=");
            if (pair[0].equals(key)) return pair[1];
        }
        return null;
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