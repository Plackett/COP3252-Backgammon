import java.net.Socket;
import java.net.ServerSocket;
import java.net.InetSocketAddress;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.awt.Point;
import java.io.IOException;
import java.util.concurrent.ConcurrentLinkedQueue; // turns out java.util.concurrent was useful

public class NetworkPlayer implements Player {
    private Socket s; // client side socket
    private ServerSocket ss; // server side socket
    private DataInputStream in;
    private DataOutputStream out;
    private final int color; // player color
    private final ConcurrentLinkedQueue<String> messages = new ConcurrentLinkedQueue<String>(); //back and forth status messages not like chat messages or anything
    private String connError; // connection error string
    private boolean flipFlop = false; // gets set to true when a player ends their turn and then flips back and forth as the turns go

    public NetworkPlayer(Socket socket, int c) {
        s = socket;
        color = c;
        // needs to be in try-catch
        // set streams from socket
        //in = new DataInputStream(s.getInputStream());
        //out = new DataOutputStream(s.getOutputStream());

        // start a thread to read messages
        Thread reader = new Thread(() -> {
            try {
                // constantly checks for new events in the game
                while(!s.isClosed()) {
                    messages.add(in.readUTF());
                }
            } catch(IOException e) {
                if(!s.isClosed()) connError = "Message Reader Error: " + e.getMessage();
            }
        }, "backgammon-message-reader");

        reader.setDaemon(true);
        reader.start();
    }

    public static NetworkPlayer host(int port, int remoteColor) {
        try(ServerSocket server = new ServerSocket(port)) {
            Socket socket = server.accept();
            return new NetworkPlayer(socket,remoteColor);
        } catch (IOException e) {
            System.out.println("Error hosting game: " + e.getMessage());
            System.exit(1);
        }
        return null;
    }

    public static NetworkPlayer join(String address, int port, int remoteColor) {
        try {
            Socket socket = new Socket();
            // try connecting to a host for 10000 milliseconds (10 seconds)
            socket.connect(new InetSocketAddress(address,port),10000);
            return new NetworkPlayer(socket,remoteColor);
        } catch (IOException e) {
            System.out.println("Error joining game at address " + address + " and port " + port + ": " + e.getMessage());
            System.exit(1);
        }
        return null;
    }

    // the only synchronized function, this function sends action data between the users
    private synchronized void send(String message) {
        if(s.isClosed() || connError != null) return;

        try {
            out.writeUTF(message);
            out.flush();
        } catch(IOException e) {
            connError = "Failed to send message over network: " +e.getMessage();
            try {
                s.close();
            } catch (IOException e2) {
                System.out.println("Something has gone seriously wrong: " + e2.getMessage());
                System.exit(1);
            }
        }
    }

    public boolean handleClick(GameData old, BoardUtility oldgeom, Point p) {
        return false;
    }

    public boolean handleAction(GameData old, PlayerAction action) {
        return false;
    }
}
