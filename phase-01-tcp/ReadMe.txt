Project Structure
This application was developed using **Apache NetBeans IDE**. To simulate multiple distinct users, the project is structured as five entirely separate Java projects:
*Server Project: Contains the main server logic.
*Client Projects (x4): Four individual client projects to demonstrate simultaneous multi-client connection capabilities.


## How to Compile and Run (Using Apache NetBeans)
Because the project is separated into distinct NetBeans projects, follow these steps to test the communication:

Step 1: Open the Projects
1. Launch Apache NetBeans IDE.
2. Choose File > Open Project and browse to phase-01-tcp.
3. Navigate to the extracted submission folder.
4. Select and open all five project folders (the 1 Server project and the 4 Client projects).

Step 2: Start the Server (Crucial First Step)
1. In the NetBeans Projects window on the left, right-click on the Server project.
2. Select Run (or open the main Server `.java` file and click the green Play button).
3. Check the NetBeans Output console at the bottom of the screen. You should see a message indicating the server is active, listening on its port, and waiting for clients.

Step 3: Start the Clients
1. Right-click on the first Client project and select Run.
2. The client sends its built-in example ID, name and current timestamp automatically. 
3. Verify that the server's Output console prints the received data, and the client's Output console displays the server's confirmation.
4. To test simultaneous connections, right-click and Run the remaining three Client projects at the same time. 
5. Use the tabs on the side of the NetBeans Output window to switch between the different running client instances and the server to view the real-time interaction.

For a command-line build, follow the Phase 1 instructions in the repository README.md.

note ***
to see the images in the Repot document zoom in using ctrl/+
