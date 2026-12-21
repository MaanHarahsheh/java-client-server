/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package httpclint;
import java.io.*;
import java.net.*;
import java.util.Scanner;

public class HttpClint {

  


    public static void main(String[] args) {
        // send post request 
        System.out.println("Starting Phase 3 Stress Test...");
        
        // Launch 10 concurrent clients
        Thread[] clients = new Thread[10];
        Scanner sc=new Scanner(System.in);
        System.out.println("inter the id");
        String id =sc.next();
        
        for (int i = 0; i < 10; i++) {
            final int clientId = i; // Used to create unique IDs
            
            clients[i] = new Thread(() -> {//this is a lambda expression insted of making class that implments runnple and have run method with thesendRequest insidet
                // Each client sends 5 POST requests
                for (int j = 0; j < 5; j++) {
                    // Create a unique ID so we can track the records
                    int name = clientId+j;
                    
                    String studentId =  id + clientId + "_" + j; 
                    String postData = "{\"id\": \"" + studentId + "\", \"name\": \"Student " + name + "\", \"major\": \"SE\"}";
                    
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
        
       System.out.println("\n--- Testing 2-Second Timeout Warning Scenario ---");

        // Thread A: Sends "sleep" to hold the lock for 3 seconds
        new Thread(() -> {
            String sleepData = "{\"id\": \"999\", \"name\": \"sleep\", \"major\": \"TEST\"}";
            sendRequest("POST", "/student", sleepData);
        }).start();

        // Wait 200ms to make sure Thread A grabs the lock first
        try { Thread.sleep(280); } catch (InterruptedException e) {}

        // Thread B: Sends a normal request but will be blocked for > 2 seconds
        // This will cause the server to print the "WARNING" in its console.
        new Thread(() -> {
            String normalData = "{\"id\": \"1000\", \"name\": \"Maan\", \"major\": \"SE\"}";
            sendRequest("POST", "/student", normalData);
        }).start();

        // Wait 4 seconds for this specific test to finish before the next step
        try { Thread.sleep(4000); } catch (InterruptedException e) {}
        // =====================================================================
        
        
        // After all POSTs are done, send a GET request to verify
        System.out.println("\n--- Stress Test Complete. Verifying one of the new records ---");
        System.out.println("inter the id for the student in this format the id you interd befor and 0-9 and _ and 0-4 like  \"DEMO0_2\"");
        String thid=sc.next();
        sendRequest("GET", "/student?id="+thid, null);
    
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
    

