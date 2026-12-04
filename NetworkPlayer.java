import java.net.Socket;
import java.net.ServerSocket;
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

        // set streams from socket
        in = new DataInputStream(s.getInputStream());
        out = new DataOutputStream(s.getOutputStream());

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
    }

    public boolean handleClick(GameData old, BoardUtility oldgeom, Point p) {
        return false;
    }

    public boolean handleAction(GameData old, PlayerAction action) {
        return false;
    }
}
