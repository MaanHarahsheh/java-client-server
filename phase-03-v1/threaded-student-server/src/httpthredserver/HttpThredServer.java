/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package httpthredserver;

import java.io.*;
import java.net.*;
import java.util.*;

/**
 *
 * @author mhmaa
 */

public class HttpThredServer {
    public final static List<String> studentDatabase = new ArrayList<>();
   
public static final java.util.concurrent.locks.ReentrantReadWriteLock dbLock = new java.util.concurrent.locks.ReentrantReadWriteLock();
    static int num=0;
    /**
     * @param args the command line arguments
     */
    public static void main(String[] args) {
       int port = 8080;
        try (ServerSocket serverSocket = new ServerSocket(port)) {
            System.out.println("Server started on port " + port);
            
            while (true) {//establishing connection with the clint
                System.out.println("server wating for clint");
                
                //try(resources) makes an error becouese it close the resources in the end of the block
                try{
                    Socket socket = serverSocket.accept();
                    System.out.println("New connection established.");
                    
                    System.out.println("numOfOpertion:"+ ++num);
                    
                    Thread clint =new Thread(new ClientHandler(socket));
                    clint.start();
                    
                    System.out.println();
                    System.out.println("-----------------------------------------------");
                    
                } catch (IOException e) {
                    System.err.println("Error handling client: " + e.getMessage());
                }
            }
        } catch (IOException e) {//if the port is occupied by another application 
            System.err.println("Could not listen on port " + port);//System.err.println(""); is for outputing errors
        }
    }
    
}
