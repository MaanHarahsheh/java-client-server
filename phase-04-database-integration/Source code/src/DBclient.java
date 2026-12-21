import java.io.*;
import java.net.*;
import java.util.Scanner;


public class DBclient {

    static final String HOST = "localhost";
    static final int    PORT = 8080;

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        while (true) {
            printMenu();
            System.out.print("Choose an option: ");
            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1" -> viewAllCourses();
                case "2" -> enrollInCourse(scanner);
                case "3" -> dropCourse(scanner);
                case "4" -> viewMyEnrolledCourses(scanner);
                case "5" -> addNewStudent(scanner);
                case "6" -> {
                    System.out.println("Goodbye!");
                    return;
                }
                default  -> System.out.println("Invalid option. Try again.\n");
            }
        }
    }

    
    static void printMenu() {
        System.out.println("========================================");
        System.out.println("  Student Registration System - Client  ");
        System.out.println("========================================");
        System.out.println("1. View all available courses");
        System.out.println("2. Enroll in a course");
        System.out.println("3. Drop a course");
        System.out.println("4. View my enrolled courses");
        System.out.println("5. Add a new student record");
        System.out.println("6. Exit");
        System.out.println("----------------------------------------");
    }

    
    static void viewAllCourses() {
        String response = sendRequest("GET", "/courses", "");
        System.out.println("\n" + response + "\n");
    }

    
    static void enrollInCourse(Scanner scanner) {
        System.out.print("Enter your Student ID: ");
        String studentId = scanner.nextLine().trim();

        System.out.print("Enter Course ID to enroll in: ");
        String courseId = scanner.nextLine().trim();

        String body     = "student_id=" + studentId + "&course_id=" + courseId;
        String response = sendRequest("POST", "/enroll", body);
        System.out.println("\n" + response + "\n");
    }

  

    static void dropCourse(Scanner scanner) {
        System.out.print("Enter your Student ID: ");
        String studentId = scanner.nextLine().trim();

        System.out.print("Enter Course ID to drop: ");
        String courseId = scanner.nextLine().trim();

        String body     = "student_id=" + studentId + "&course_id=" + courseId;
        String response = sendRequest("DELETE", "/enroll", body);
        System.out.println("\n" + response + "\n");
    }

    
    static void viewMyEnrolledCourses(Scanner scanner) {
        System.out.print("Enter your Student ID: ");
        String studentId = scanner.nextLine().trim();

        String response = sendRequest("GET", "/student/" + studentId + "/courses", "");
        System.out.println("\n" + response + "\n");
    }

    
    static void addNewStudent(Scanner scanner) {
        System.out.print("Enter student name:  ");
        String name = scanner.nextLine().trim();

        System.out.print("Enter student email: ");
        String email = scanner.nextLine().trim();

        System.out.print("Enter student major: ");
        String major = scanner.nextLine().trim();


        String body     = "name=" + name + "&email=" + email + "&major=" + major;
        String response = sendRequest("POST", "/student", body);
        System.out.println("\n" + response + "\n");
    }

    
    static String sendRequest(String method, String path, String body) {
        try (Socket socket = new Socket(HOST, PORT)) {

            PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
            BufferedReader in = new BufferedReader(
                new InputStreamReader(socket.getInputStream()));

            
            out.print(method + " " + path + " HTTP/1.1\r\n");
            out.print("Host: " + HOST + "\r\n");
            out.print("Content-Length: " + body.length() + "\r\n");
            out.print("Connection: close\r\n");
            out.print("\r\n");       
            if (!body.isEmpty()) {
                out.print(body);
            }
            out.flush();

            
            String statusLine = in.readLine();

            
            String headerLine;
            while ((headerLine = in.readLine()) != null && !headerLine.isEmpty()) {
                
            }

            
            StringBuilder responseBody = new StringBuilder();
            String line;
            while ((line = in.readLine()) != null) {
                responseBody.append(line).append("\n");
            }

            
            String statusCode = statusLine != null ? statusLine.split(" ")[1] : "???";
            return "[" + statusCode + "] " + responseBody.toString().trim();

        } catch (IOException e) {
            return "[ERROR] Could not connect to server: " + e.getMessage();
        }
    }
}