/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package httpclint1;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

/**
 *
 * @author mhmaa
 */
public class HttpClint1 {

    /**
     * @param args the command line arguments
     */
    public static void main(String[] args) {
        // send post request 
        String postData = "{\"id\": \"900002\", \"name\": \"Laith Bitar\", \"major\": \"SE\"}";//if  delete this line or make it a comment the clint will send a onle get request
        sendRequest("POST", "/student", postData);

        // send get request 
        sendRequest("GET", "/student?id=900002", null);//if  delete this line or make it a comment the clint will send a onle post request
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
