package httpthredserver;

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
import java.io.*;
import java.net.*;
import java.util.*;
import java.util.concurrent.TimeUnit;
/**
 *
 * @author mhmaa
 */

public class ClientHandler implements Runnable{
    final private Socket socket; 
    public ClientHandler(Socket socket){
        this.socket=socket;
    }
    public void run(){
        try {
            handleClient(socket);
            
        } catch (IOException ex) {
            System.getLogger(ClientHandler.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
        finally{
            try {
                socket.close();
            } catch (IOException ex) {
                System.getLogger(ClientHandler.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
            }
        }
    
    
    }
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

            try {
                // Requirement: Try to acquire read lock with 2-second timeout 
                if (HttpThredServer.dbLock.readLock().tryLock(2, TimeUnit.SECONDS)) {
                    try {
                        // Requirement : GET requests are now concurrent 
                        for (String studentJson : HttpThredServer.studentDatabase) {
                            if (studentJson.contains("\"id\": \"" + id + "\"")) {
                                foundStudent = studentJson;
                                break;
                            }
                        }
                    } finally {
                        HttpThredServer.dbLock.readLock().unlock();
                    }
                } else {
                    // Requirement : Log warning if wait > 2 seconds 
                    System.out.println("WARNING: Thread waited > 2 seconds for Read Lock");
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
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
            try {
    // Attempt to get the write lock with a 2-second timeout 
                if (HttpThredServer.dbLock.writeLock().tryLock(2, TimeUnit.SECONDS)) {
                    try {
                        // Mutually exclusive write operation 
                        HttpThredServer.studentDatabase.add(jsonBody);
                        System.out.println("Record added. Total Count: " + HttpThredServer.studentDatabase.size());
                    } finally {
                        HttpThredServer.dbLock.writeLock().unlock();
                    }
                } else {
                    // Log warning if waiting > 2 seconds 
                    System.out.println("WARNING: POST thread waited > 2 seconds for lock");
                }
            } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
            
            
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
