/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package clint1;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.Socket;
import java.time.LocalDateTime;

/**
 *
 * @author mhmaa
 */
public class Clint1 {

    /**
     * @param args the command line arguments
     */
    public static void main(String[] args) throws IOException {
        final int STUDENT_ID=900001;
        final String STUDENT_NAME="Maan Harahsheh";
        LocalDateTime TIMESTAMP = LocalDateTime.now();
        
        
        
        Socket socket=new Socket("127.0.0.1",5000);
        System.out.println("clint connected to server");
        
        InputStream in=socket.getInputStream();
        OutputStream out=socket.getOutputStream();
        
        out.write((STUDENT_ID+","+STUDENT_NAME+","+TIMESTAMP).getBytes());
        
        byte[] message=new byte[1024];
        in.read(message);
        System.out.println(new String(message).trim());
        socket.close();
    }
    
}
