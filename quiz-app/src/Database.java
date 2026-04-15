import java.sql.*;
import org.json.*;

public class Database {
    private static final String URL = "jdbc:mysql://localhost:3306/quiz_app";
    private static final String USER = "root";
    private static final String PASSWORD = "srmsucks67"; // Change this!
    
    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            e.printStackTrace();
        }
    }
    
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
    
    public static String login(String username, String password) {
        try (Connection conn = getConnection()) {
            String sql = "SELECT id, role FROM users WHERE username = ? AND password = ?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, username);
            stmt.setString(2, password);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                JSONObject json = new JSONObject();
                json.put("success", true);
                json.put("userId", rs.getInt("id"));
                json.put("role", rs.getString("role"));
                json.put("username", username);
                return json.toString();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return "{\"success\":false}";
    }
    
    public static String createQuiz(int teacherId, String title) {
        try (Connection conn = getConnection()) {
            String sql = "INSERT INTO quizzes (teacher_id, title) VALUES (?, ?)";
            PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            stmt.setInt(1, teacherId);
            stmt.setString(2, title);
            stmt.executeUpdate();
            
            ResultSet rs = stmt.getGeneratedKeys();
            if (rs.next()) {
                return "{\"success\":true,\"quizId\":" + rs.getInt(1) + "}";
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return "{\"success\":false}";
    }
    
    public static String addQuestion(int quizId, String questionText, String optA, String optB, 
                                    String optC, String optD, String correct, int timer) {
        try (Connection conn = getConnection()) {
            String sql = "INSERT INTO questions (quiz_id, question_text, option_a, option_b, " +
                        "option_c, option_d, correct_answer, timer_seconds) VALUES (?,?,?,?,?,?,?,?)";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, quizId);
            stmt.setString(2, questionText);
            stmt.setString(3, optA);
            stmt.setString(4, optB);
            stmt.setString(5, optC);
            stmt.setString(6, optD);
            stmt.setString(7, correct);
            stmt.setInt(8, timer);
            stmt.executeUpdate();
            return "{\"success\":true}";
        } catch (Exception e) {
            e.printStackTrace();
        }
        return "{\"success\":false}";
    }
    
    public static String getTeacherQuizzes(int teacherId) {
        JSONArray quizzes = new JSONArray();
        try (Connection conn = getConnection()) {
            String sql = "SELECT q.id, q.title, COUNT(DISTINCT qs.id) as question_count, " +
                        "AVG(s.score * 100.0 / s.total_questions) as avg_score " +
                        "FROM quizzes q " +
                        "LEFT JOIN questions qs ON q.id = qs.quiz_id " +
                        "LEFT JOIN scores s ON q.id = s.quiz_id " +
                        "WHERE q.teacher_id = ? " +
                        "GROUP BY q.id, q.title";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, teacherId);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                JSONObject quiz = new JSONObject();
                quiz.put("id", rs.getInt("id"));
                quiz.put("title", rs.getString("title"));
                quiz.put("questionCount", rs.getInt("question_count"));
                quiz.put("avgScore", rs.getDouble("avg_score"));
                quizzes.put(quiz);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return quizzes.toString();
    }
    
    public static String getTopScores(int quizId) {
        JSONArray scores = new JSONArray();
        try (Connection conn = getConnection()) {
            String sql = "SELECT u.username, s.score, s.total_questions, s.submitted_at " +
                        "FROM scores s JOIN users u ON s.student_id = u.id " +
                        "WHERE s.quiz_id = ? ORDER BY s.score DESC LIMIT 10";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, quizId);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                JSONObject score = new JSONObject();
                score.put("username", rs.getString("username"));
                score.put("score", rs.getInt("score"));
                score.put("total", rs.getInt("total_questions"));
                scores.put(score);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return scores.toString();
    }
    
    public static String getAllQuizzes() {
        JSONArray quizzes = new JSONArray();
        try (Connection conn = getConnection()) {
            String sql = "SELECT q.id, q.title, u.username as teacher, COUNT(qs.id) as question_count " +
                        "FROM quizzes q " +
                        "JOIN users u ON q.teacher_id = u.id " +
                        "LEFT JOIN questions qs ON q.id = qs.quiz_id " +
                        "GROUP BY q.id, q.title, u.username";
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql);
            
            while (rs.next()) {
                JSONObject quiz = new JSONObject();
                quiz.put("id", rs.getInt("id"));
                quiz.put("title", rs.getString("title"));
                quiz.put("teacher", rs.getString("teacher"));
                quiz.put("questionCount", rs.getInt("question_count"));
                quizzes.put(quiz);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return quizzes.toString();
    }
    
    public static String getQuizQuestions(int quizId) {
        JSONArray questions = new JSONArray();
        try (Connection conn = getConnection()) {
            String sql = "SELECT * FROM questions WHERE quiz_id = ?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, quizId);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                JSONObject q = new JSONObject();
                q.put("id", rs.getInt("id"));
                q.put("question", rs.getString("question_text"));
                q.put("optionA", rs.getString("option_a"));
                q.put("optionB", rs.getString("option_b"));
                q.put("optionC", rs.getString("option_c"));
                q.put("optionD", rs.getString("option_d"));
                q.put("correct", rs.getString("correct_answer"));
                q.put("timer", rs.getInt("timer_seconds"));
                questions.put(q);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return questions.toString();
    }
    
    public static String submitScore(int studentId, int quizId, int score, int total) {
        try (Connection conn = getConnection()) {
            String sql = "INSERT INTO scores (student_id, quiz_id, score, total_questions) VALUES (?,?,?,?)";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, studentId);
            stmt.setInt(2, quizId);
            stmt.setInt(3, score);
            stmt.setInt(4, total);
            stmt.executeUpdate();
            return "{\"success\":true}";
        } catch (Exception e) {
            e.printStackTrace();
        }
        return "{\"success\":false}";
    }
}