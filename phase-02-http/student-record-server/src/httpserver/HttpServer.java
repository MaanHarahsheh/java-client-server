/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package httpserver;
import java.io.*;
import java.net.*;
import java.util.*;

public class HttpServer {

    // In-memory storage for students [cite: 24]
    private static List<String> studentDatabase = new ArrayList<>();

    public static void main(String[] args) {
        //opening a server socket in a port
        int port = 8080;
        try (ServerSocket serverSocket = new ServerSocket(port)) {
            System.out.println("Server started on port " + port);

            while (true) {//establishing connection with the clint
                System.out.println("server wating for clint");
                try (Socket clientSocket = serverSocket.accept()) {
                    System.out.println("New connection established.");
                    handleClient(clientSocket);
                    System.out.println("-----------------------------------------------");
                } catch (IOException e) {
                    System.err.println("Error handling client: " + e.getMessage());
                }
            }
        } catch (IOException e) {//if the port is occupied by another application 
            System.err.println("Could not listen on port " + port);//System.err.println(""); is for outputing errors
        }
    }
    //this method handles the get and post recust form clint if conaction is established 
    private static void handleClient(Socket client) throws IOException {
        BufferedReader in = new BufferedReader(new InputStreamReader(client.getInputStream()));
        PrintWriter out = new PrintWriter(client.getOutputStream());
        System.out.println("server wating for information form clint");
        String requestLine = in.readLine();
        if (requestLine == null) return;

        
        String[] tokens = requestLine.split(" ");
        String method = tokens[0];
        String url = tokens[1];

        //get method for retrieve a student record
        if (method.equals("GET") && url.startsWith("/student?id=")) {
            String id = url.split("id=")[1];
            String foundStudent = null;
            for (String studentJson : studentDatabase) {
                if (studentJson.contains("\"id\": \"" + id + "\"")) {
                    foundStudent = studentJson;
                    break; 
                }
            }

            if (foundStudent != null) {
                sendResponse(out, "200 OK", foundStudent);
            } else {
                sendResponse(out, "404 Not Found", "{\"error\": \"Student ID not found.\"}");
            }
        } 
       //post method accept and store a new student record
        else if (method.equals("POST") && url.equals("/student")) {
            int contentLength = 0;
            String line;
           
            while (!(line = in.readLine()).isEmpty()) {
                if (line.startsWith("Content-Length:")) {
                    contentLength = Integer.parseInt(line.split(":")[1].trim());//[1]
                }
            }
         
            char[] body = new char[contentLength];
            in.read(body, 0, contentLength);//this in.read method (the array to stor in, the first index to star from,tells Java exactly how many characters to pull from the network )
            String jsonBody = new String(body);
            
       
            String id = jsonBody.split("\"id\": \"")[1].split("\"")[0];
            studentDatabase.add(jsonBody);
            
            sendResponse(out, "200 OK", "{\"message\": \"Student registered successfully.\"}"); 
        } else {
            sendResponse(out, "400 Bad Request", "{\"error\": \"Invalid Request\"}"); 
        }
    }
     //send massage for the user
    private static void sendResponse(PrintWriter out, String status, String body) {
        out.print("HTTP/1.1 " + status + "\r\n");//print methodIt automatically converts whatever you give it into a String
        out.print("Content-Type: application/json\r\n"); 
        out.print("Content-Length: " + body.length() + "\r\n"); 
        out.print("\r\n");
        out.print(body);
        out.flush();
    }

}
