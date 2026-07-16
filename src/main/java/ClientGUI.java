// import java.io.IOException;
// import java.io.ObjectInputStream;
// import java.io.ObjectOutputStream;
// import java.net.Socket;
// 
// // Networking/GUI Class: ClientGUI
// // Unused stub for connecting to the server and displaying screens;
// // the actual GUI flow lives in JavaFXTemplate and the *View classes instead
// public class ClientGUI {
// 
//     // ClientGUI's Variables: Socket and I/O Streams
//     // ____________________________________
//     private Socket socket;
//     private ObjectOutputStream out;
//     private ObjectInputStream in;
//     // ____________________________________
// 
// 
//     // ClientGUI's Methods: ConnectToServer(), DisplayWelcomeScreen(),
//     // DisplayGameScreen(), DisplayResultScreen()
//     // ________________________________________________________________________
// 
//     // ConnectToServer() - Opens a socket connection to the server's ip/PORT
//     // and sets up the object streams
//     public void connectToServer(String ip, int PORT) {
//         try {
//             //Connecting to the servers ip address and port
//             socket = new Socket(ip, PORT);
// 
//             //Setting up the communication to teh server
//             out = new ObjectOutputStream(socket.getOutputStream());
//             in = new ObjectInputStream(socket.getInputStream());
//         } catch (IOException e) {
//             e.printStackTrace();
//         }
//     }
// 
//     // DisplayWelcomeScreen() - Unimplemented (not used)
//     public void displayWelcomeScreen() {
// 
//     }
// 
//     // DisplayGameScreen() - Unimplemented (not used)
//     public void displayGameScreen() {
// 
//     }
// 
//     // DisplayResultScreen() - Unimplemented (not used)
//     public void displayResultScreen() {
// 
//     }
// 
//     // ________________________________________________________________________
// }
