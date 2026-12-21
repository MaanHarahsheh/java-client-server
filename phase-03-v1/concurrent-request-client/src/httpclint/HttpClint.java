/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package httpclint;
import java.io.*;
import java.net.*;

public class HttpClint {

  


    public static void main(String[] args) {
        // send post request 
        System.out.println("Starting Phase 3 Stress Test...");
        
        // Launch 10 concurrent clients
        Thread[] clients = new Thread[10];
        
        for (int i = 0; i < 10; i++) {
            final int clientId = i; // Used to create unique IDs
            
            clients[i] = new Thread(() -> {//this is a lambda expression insted of making class that implments runnple and have run method with thesendRequest insidet
                // Each client sends 5 POST requests
                for (int j = 0; j < 5; j++) {
                    // Create a unique ID so we can track the records
                    String studentId = "900001_" + clientId + "_" + j; 
                    String postData = "{\"id\": \"" + studentId + "\", \"name\": \"Student " + clientId + "-" + j + "\", \"major\": \"SE\"}";
                    
                    sendRequest("POST", "/student", postData);
                    
                }
            });
            
            clients[i].start();
        }

        // Wait for all 10 client threads to finish processing
        for (Thread client : clients) {
            try {
                client.join();
            } catch (InterruptedException e) {
                System.err.println("Thread interrupted: " + e.getMessage());
            }
        }

        // After all POSTs are done, send a GET request to verify
        System.out.println("\n--- Stress Test Complete. Verifying one of the new records ---");
        sendRequest("GET", "/student?id=900001", null);
    
    }
//send the post and get request
    private static void sendRequest(String method, String path, String body) {
        try (Socket socket = new Socket("localhost", 8080);
             PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
             BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {

            // Build HTTP Request 
            out.print(method + " " + path + " HTTP/1.1\r\n");
            out.print("Host: localhost:8080\r\n");
            out.print("Content-Type: application/json\r\n");
            if (body != null) {
                out.print("Content-Length: " + body.length() + "\r\n");
                out.print("\r\n");
                out.print(body);
            } else {
                out.print("\r\n");
            }
            out.flush();

            //parse and display response 
            System.out.println("--- Response for " + method + " ---");
            String line;
            while ((line = in.readLine()) != null) {
                System.out.println(line);
            }
            System.out.println();

        } catch (IOException e) {
            System.err.println("Client Error: " + e.getMessage());
        }
    }

}
    

