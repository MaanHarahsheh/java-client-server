/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package server;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.ServerSocket;
import java.net.Socket;

/**
 *
 * @author mhmaa
 */
public class Server {

    /**
     * @param args the command line arguments
     */
    public static void main(String[] args) throws IOException {
        ServerSocket server=new ServerSocket(5000);
        System.out.println("Server started on port 5000");
        
        while(true){
            System.out.println("server wating for clint");
            
            Socket socket =server.accept();
            System.out.println("New connection established.");
            
            InputStream in=socket.getInputStream();
            OutputStream out=socket.getOutputStream();
            System.out.println("server wating for information form clint");
            
            byte[] message=new byte[1024];
            in.read(message);
            String ms=new String(message).trim();
            String[] temp=ms.split(",");
            System.out.println("STUDENT_ID: "+temp[0]);
            System.out.println("STUDENT_NAME: "+temp[1]);
            System.out.println("TIMESTAMP: "+temp[2]);
            
            out.write(("Hello "+temp[1]).getBytes());
            System.out.println("_________________________________________________");
            socket.close();     
        }
    }
    
}
