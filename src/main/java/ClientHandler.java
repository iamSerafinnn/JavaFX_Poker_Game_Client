// import java.io.BufferedReader;
// import java.io.IOException;
// import java.io.InputStreamReader;
// import java.io.PrintWriter;
// import java.net.Socket;
// 
// // Networking Class: ClientHandler
// // Processes the poker game for a single connected client. Runs on its
// // own thread so the Server can handle multiple clients at once.
// public class ClientHandler implements Runnable {
// 
//     // ClientHandler's Variables: Socket, Server, PokerInfo, and I/O Streams
//     // ____________________________________
//     private Socket socket;
//     private Server server;
//     private PokerInfo pokerInfo;
//     private BufferedReader in;
//     private PrintWriter out;
//     // ____________________________________
// 
// 
//     // ClientHandler's Methods: Constructor, Run(), Close()
//     // ________________________________________________________________________
// 
//     // Constructor: Adds the passed in socket, server, and constructs PokerInfo
//     public ClientHandler(Socket socket, Server server) {
//         //Adds the passed in socket, server, and constructs PokerInfo
//         this.socket = socket;
//         this.server = server;
//         this.pokerInfo = new PokerInfo();
//     }
// 
//     // Run() - Sets up the client's I/O streams; once the connection ends,
//     // closes everything and removes this handler from the server
//     @Override
//     public void run() {
//         try {
//             //Set up the communication between the client and the server
//             //to send and receive data through sockets
//             out = new PrintWriter(socket.getOutputStream(), true);
//             in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
//         } catch (IOException e) {
//             e.printStackTrace();
//         } finally {
//             close();
//             server.removeClient(this);
//         }
//     }
// 
//     // Close() - Closes the client handler's socket and streams
//     public void close() {
//         try {
//             //Closing the client socket
//             if (socket != null && !socket.isClosed()) {
//                 socket.close();
//             }
// 
//             //Close the output streams
//             if (in != null) {in.close();}
//             if (out != null) {out.close();}
//         } catch (IOException e) {
//             e.printStackTrace();
//         }
//     }
// 
//     // ________________________________________________________________________
// }
