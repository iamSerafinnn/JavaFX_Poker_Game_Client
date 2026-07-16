import java.io.*;
import java.net.Socket;

// Networking Class: Client
// Handles this machine's socket connection to the game Server
public class Client {

    // Client's Variables: Socket, PokerInfo, and I/O Streams
    // ____________________________________
    private Socket socket;
    private PokerInfo pokerInfo;
    private ObjectInputStream in;
    private ObjectOutputStream out;
    // ____________________________________


    // Client's Methods: StartClient(), SendData(), ReceivedData(), Close()
    // ________________________________________________________________________

    // StartClient() - Connects to the server at the given ip/PORT and
    // sets up the object streams used to send/receive PokerInfo
    public boolean startClient(String ip, int PORT) {
        try {
            //Connecting to the server
            socket = new Socket(ip, PORT);

            //Set up the communication between the client and the server
            //to send and receive data through sockets. The ObjectOutputStream
            //must be created (and flushed) before the ObjectInputStream on both
            //ends, or both sides deadlock waiting on each other's stream header.
            out = new ObjectOutputStream(socket.getOutputStream());
            out.flush();
            in = new ObjectInputStream(socket.getInputStream());

            // Connection passed thus returning true
            return true;
        } catch (IOException e) {
            e.printStackTrace();
            System.err.println("Failed to connect to server...");
            return false;
        }
    }

    // SendData() - Sends the current PokerInfo state to the server
    public void sendData(PokerInfo pokerInfo) {
        try {
            //pokerInfo needs to be initialized first
            if (pokerInfo == null) {
                return;
            }

            //Sending the data of pokerInfo to the server
            out.writeObject(pokerInfo);
            out.flush();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // ReceivedData() - Receiving the updated pokerInfo from the server
    public PokerInfo receivedData() {
        try {
            //Receiving and returning the updated pokerInfo.
            PokerInfo receivedData = (PokerInfo) in.readObject();
            return receivedData;
        } catch (IOException e) {
            e.printStackTrace();
        } catch (ClassNotFoundException e) {
            throw new RuntimeException(e);
        }
        return null;
    }

    // Close() - Closes the client's socket and streams
    public void close() {
        try {
            //Closing the client socket
            if (socket != null && !socket.isClosed()) {
                socket.close();
            }

            //Close the output streams
            if (in != null) {in.close();}
            if (out != null) {out.close();}
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // ________________________________________________________________________
}
