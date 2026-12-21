Project Structure
This application was developed using **Apache NetBeans IDE**. To simulate multiple distinct users, the project is structured as Four entirely separate Java projects:
*Server Project: Contains the main server logic.
*Client Projects (x3): three individual client projects to demonstrate simultaneous multi-client connection capabilities.


## How to Compile and Run (Using Apache NetBeans)
Because the project is separated into distinct NetBeans projects, follow these steps to test the communication:

Step 1: Open the Projects
1. Launch Apache NetBeans IDE.
2. Choose File > Open Project and browse to phase-02-http.
3. Navigate to the extracted submission folder.
4. Select and open all Four project folders (the 1 Server project and the 3 Client projects).

Step 2: Start the Server (Crucial First Step)
1. In the NetBeans Projects window on the left, right-click on the Server project.
2. Select Run (or open the main Server `.java` file and click the green Play button).
3. Check the NetBeans Output console at the bottom of the screen. You should see a message indicating the server is active, listening on its port, and waiting for clients.

Step 3: Start the Clients
1. Right-click on the first Client project and select Run.
2. To try the other clients, run the two remaining client projects. 
3. Use the tabs on the side of the NetBeans Output window to switch between the different running client instances and the server to view the real-time interaction.

For a command-line build, use the Phase 2 server and client classes listed in the repository README.md.

note ***
to see the images in the Repot document zoom in using ctrl/+
