import javax.swing.JPanel;
import java.awt.Graphics;

/**
 *  This class holds a board and pieces and gameData and manages a game
 */
public class Game extends JPanel {
    Board board;
    BoardUtility geom;
    Pieces pieces;
    GameData data;

    public Game(Board b, Pieces p, GameData d, BoardUtility g) {
        board = b;
        data = d;
        pieces = p;
        geom = g;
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
