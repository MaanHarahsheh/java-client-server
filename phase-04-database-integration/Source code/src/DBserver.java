import java.io.*;
import java.net.*;
import java.sql.*;


public class DBserver {

    
    static final String DB_URL  = System.getenv("PORTFOLIO_DB_URL");
    static final String DB_USER = System.getenv("PORTFOLIO_DB_USER");
    static final String DB_PASS = System.getenv("PORTFOLIO_DB_PASSWORD");

    public static void main(String[] args) throws Exception {
        int port = 8080;
        ServerSocket serverSocket = new ServerSocket(port);
        System.out.println("Server listening on port " + port);

        while (true) {
            Socket clientSocket = serverSocket.accept();          
            Thread t = new Thread(new ClientHandler(clientSocket)); 
            t.start();
        }
    }
}


class ClientHandler implements Runnable {

    private final Socket socket;

    ClientHandler(Socket socket) {
        this.socket = socket;
    }

    @Override
    public void run() {
        try (
            BufferedReader in  = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            PrintWriter    out = new PrintWriter(socket.getOutputStream(), true)
        ) {
            String requestLine = in.readLine();
            if (requestLine == null || requestLine.isEmpty()) return;

            System.out.println("Request: " + requestLine);
            String[] parts  = requestLine.split(" ");
            String   method = parts[0];
            String   path   = parts[1];

            int contentLength = 0;
            String headerLine;
            while (!(headerLine = in.readLine()).isEmpty()) {
                if (headerLine.toLowerCase().startsWith("content-length:")) {
                    contentLength = Integer.parseInt(headerLine.split(":")[1].trim());
                }
            }

            String body = "";
            if (contentLength > 0) {
                char[] buf = new char[contentLength];
                in.read(buf, 0, contentLength);
                body = new String(buf);
            }

            String response;
            if(method.equals("GET")    && path.equals("/courses"))
                response = getCourses();
            else if (method.equals("GET")    && path.startsWith("/student/"))
                response = getStudentCourses(path);
            else if (method.equals("POST")   && path.equals("/enroll"))
                 response = enroll(body);
            else if (method.equals("DELETE") && path.equals("/enroll"))
                response = drop(body);
            else if (method.equals("POST")   && path.equals("/student"))
                response = addStudent(body);
            else 
                response = buildResponse(404, "Not Found");

            out.print(response);
            out.flush();

        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            try { socket.close(); } catch (IOException ignored) {}
        }
    }

    private Connection connect() throws SQLException {
        if (DBserver.DB_URL == null || DBserver.DB_URL.trim().isEmpty()
                || DBserver.DB_USER == null || DBserver.DB_USER.trim().isEmpty()
                || DBserver.DB_PASS == null || DBserver.DB_PASS.isEmpty()) {
            throw new SQLException("Set PORTFOLIO_DB_URL, PORTFOLIO_DB_USER and PORTFOLIO_DB_PASSWORD locally.");
        }
        return DriverManager.getConnection(DBserver.DB_URL, DBserver.DB_USER, DBserver.DB_PASS);
    }

    private String getParam(String body, String key) {
        for (String pair : body.split("&")) {
            String[] kv = pair.split("=");
            if (kv.length == 2 && kv[0].trim().equals(key)) return kv[1].trim();
        }
        return null;
    }

    private boolean isValidId(String val) {
        if (val == null) return false;
        try { return Integer.parseInt(val) > 0; }
        catch (NumberFormatException e) { return false; }
    }

    private String buildResponse(int statusCode, String bodyText) {
        String statusMsg = switch (statusCode) {
            case 200 -> "OK";
            case 400 -> "Bad Request";
            case 403 -> "Forbidden";
            case 404 -> "Not Found";
            case 409 -> "Conflict";
            default  -> "Error";
        };
        return "HTTP/1.1 " + statusCode + " " + statusMsg + "\r\n"
             + "Content-Type: text/plain\r\n"
             + "Content-Length: " + bodyText.length() + "\r\n"
             + "\r\n"
             + bodyText;
    }

    
    private String getCourses() {
        try (Connection conn = connect()) {
            String sql = """
                SELECT c.course_id, c.title, c.instructor, c.capacity, c.credits,
                       COUNT(e.enrollment_id) AS enrolled
                FROM courses c
                LEFT JOIN enrollments e ON c.course_id = e.course_id
                GROUP BY c.course_id
                """;
            Statement stmt = conn.createStatement();
            ResultSet rs   = stmt.executeQuery(sql);

            StringBuilder sb = new StringBuilder("Courses:\n");
            while (rs.next()) {
                int remaining = rs.getInt("capacity") - rs.getInt("enrolled");
                sb.append(String.format(
                    "ID:%d | %s | %s | Credits:%d | Enrolled:%d | Remaining:%d\n",
                    rs.getInt("course_id"),
                    rs.getString("title"),
                    rs.getString("instructor"),
                    rs.getInt("credits"),
                    rs.getInt("enrolled"),
                    remaining
                ));
            }
            return buildResponse(200, sb.toString());

        } catch (SQLException e) {
            return buildResponse(500, "Database error: " + e.getMessage());
        }
    }

    
    private String getStudentCourses(String path) {
        
        String[] segments = path.split("/");
        if (segments.length < 3) return buildResponse(400, "Bad Request");

        String idStr = segments[2];
        if (!isValidId(idStr)) return buildResponse(400, "Invalid student ID");

        int studentId = Integer.parseInt(idStr);

        try (Connection conn = connect()) {
            PreparedStatement check = conn.prepareStatement(
                "SELECT student_id FROM students WHERE student_id = ?");
            check.setInt(1, studentId);
            if (!check.executeQuery().next())
                return buildResponse(404, "Student with ID " + studentId + " not found");

            String sql = """
                SELECT c.course_id, c.title, c.instructor, c.credits, e.enroll_date
                FROM enrollments e
                JOIN courses c ON e.course_id = c.course_id
                WHERE e.student_id = ?
                """; 
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, studentId);
            ResultSet rs = ps.executeQuery();

            StringBuilder sb = new StringBuilder("Enrolled courses for student " + studentId + ":\n");
            boolean any = false;
            while (rs.next()) {
                any = true;
                sb.append(String.format(
                    "ID:%d | %s | %s | Credits:%d | Enrolled on:%s\n",
                    rs.getInt("course_id"),
                    rs.getString("title"),
                    rs.getString("instructor"),
                    rs.getInt("credits"),
                    rs.getString("enroll_date")
                ));
            }
            if (!any) sb.append("No enrollments found.\n");
            return buildResponse(200, sb.toString());

        } catch (SQLException e) {
            return buildResponse(500, "Database error: " + e.getMessage());
        }
    }

    
    private String enroll(String body) {
        String sidStr = getParam(body, "student_id");
        String cidStr = getParam(body, "course_id");

        if (!isValidId(sidStr) || !isValidId(cidStr))
            return buildResponse(400, "Invalid or missing student_id / course_id");

        int studentId = Integer.parseInt(sidStr);
        int courseId  = Integer.parseInt(cidStr);

        try (Connection conn = connect()) {

            
            PreparedStatement ps = conn.prepareStatement("SELECT student_id FROM students WHERE student_id = ?");
            ps.setInt(1, studentId);
            if (!ps.executeQuery().next())
                return buildResponse(404, "Student not found");

            synchronized(ClientHandler.class){
                ps = conn.prepareStatement("SELECT capacity FROM courses WHERE course_id = ?");
                ps.setInt(1, courseId);
                ResultSet rs = ps.executeQuery();
                if (!rs.next()) return buildResponse(404, "Course not found");
                int capacity = rs.getInt("capacity");

                
                ps = conn.prepareStatement("SELECT enrollment_id FROM enrollments WHERE student_id=? AND course_id=?");
                ps.setInt(1, studentId);
                ps.setInt(2, courseId);
                if (ps.executeQuery().next())
                    return buildResponse(409, "Student already enrolled in this course");

                
                ps = conn.prepareStatement("SELECT COUNT(*) FROM enrollments WHERE course_id=?");
                ps.setInt(1, courseId);
                rs = ps.executeQuery();
                rs.next();
                if (rs.getInt(1) >= capacity)
                    return buildResponse(403, "Course is full");

                
                ps = conn.prepareStatement("INSERT INTO enrollments (student_id, course_id, enroll_date) VALUES (?,?,CURDATE())");
                ps.setInt(1, studentId);
                ps.setInt(2, courseId);
                ps.executeUpdate();
            }
            return buildResponse(200, "Enrolled successfully");

        } catch (SQLException e) {
            return buildResponse(500, "Database error: " + e.getMessage());
        }
    }

    
    private String drop(String body) {
        String sidStr = getParam(body, "student_id");
        String cidStr = getParam(body, "course_id");

        
        if (!isValidId(sidStr) || !isValidId(cidStr))
            return buildResponse(400, "Invalid or missing student_id / course_id");

        int studentId = Integer.parseInt(sidStr);
        int courseId  = Integer.parseInt(cidStr);

        try (Connection conn = connect()) {

            
            PreparedStatement ps = conn.prepareStatement("SELECT student_id FROM students WHERE student_id = ?");
            ps.setInt(1, studentId);
            if (!ps.executeQuery().next())
                return buildResponse(404, "Student not found");

            synchronized(ClientHandler.class){
                ps = conn.prepareStatement("SELECT course_id FROM courses WHERE course_id = ?");
                ps.setInt(1, courseId);
                if (!ps.executeQuery().next())
                    return buildResponse(404, "Course not found");

                
                ps = conn.prepareStatement("DELETE FROM enrollments WHERE student_id=? AND course_id=?");
                ps.setInt(1, studentId);
                ps.setInt(2, courseId);
                int rows = ps.executeUpdate();
                if (rows == 0) return buildResponse(404, "Enrollment not found");
            }
            return buildResponse(200, "Dropped successfully");

        } catch (SQLException e) {
            return buildResponse(500, "Database error: " + e.getMessage());
        }
    }

    
    private String addStudent(String body) {
        String name  = getParam(body, "name");
        String email = getParam(body, "email");
        String major = getParam(body, "major");

        
        if (name == null  || name.isBlank() ||
            email == null || email.isBlank() ||
            major == null || major.isBlank())
            return buildResponse(400, "Missing or empty name, email, or major");

        
        if (!email.contains("@") || !email.contains("."))
            return buildResponse(400, "Invalid email format");

        try (Connection conn = connect()) {
            
            PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO students (name, email, major) VALUES (?,?,?)",
                Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, name);
            ps.setString(2, email);
            ps.setString(3, major);
            ps.executeUpdate();

            
            ResultSet keys = ps.getGeneratedKeys();
            if (keys.next()) {
                int newId = keys.getInt(1);
                return buildResponse(200,
                    "Student added successfully!\n" +
                    "Your Student ID is: " + newId + "\n" +
                    "Please save this ID — you will need it to enroll in courses.");
            }
            return buildResponse(200, "Student added successfully");

        } catch (SQLException e) {
            return buildResponse(500, "Database error: " + e.getMessage());
        }
    }
}