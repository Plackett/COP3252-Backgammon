import javax.swing.JPanel;
import java.awt.Graphics;

/**
 *  This class holds a board and pieces and gameData and manages a game
 */
public class Game extends JPanel {
    Board board; // helper functions that draw static game elements
    BoardUtility geom; // math for calculating board geometry and moves
    Pieces pieces; // helper functions that draw dynamic game elements
    GameData data; // serializable data that contains everything you need to get the current state of the game
    Player p1, p2; // generic interfaces that can be HumanPlayers, CPUPlayers, or NetworkPlayers
    boolean current = false; // current player? 

    public Game(Board b, Pieces p, GameData d, BoardUtility g, Player one, Player two) {
        board = b;
        data = d;
        pieces = p;
        geom = g;
        p1 = one;
        p2 = two;
        
        while(data.getWinner() == -1) {
            Move mv = current ? p1.getMove(data) : p2.getMove(data);
            mv.play(data);
        }
    }

    public void reset() {
        data.reset();
        repaint();
    }

    public void paintComponent(Graphics g) {
        geom.update(getWidth(),getHeight());
        board.update(g,geom, this);
        pieces.update(g,data, geom, this);
    }

    public void doLayout(Graphics g) {
        revalidate();
    }
}
