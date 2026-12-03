import java.net.Socket;
import java.net.ServerSocket;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.awt.Point;

public class NetworkPlayer implements Player {
	private Socket s;
	private ServerSocket ss;
	private DataInputStream in;
	private DataOutputStream out;

	public boolean handleClick(GameData old, BoardUtility oldgeom, Point p) {
		return false;	
	}

	public boolean handleAction(GameData old, PlayerAction action) {
		return false;
	}
}
