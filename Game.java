import javax.swing.JPanel;
import java.util.Graphics;

/**
 *  This class holds a board and pieces and gameData and manages a game
 */
public Game extends JPanel {
    Board board;
    Pieces pieces;
    GameData data;

    public Game(Board b, Pieces p, GameData d) {
        board = b;
        data = d;
        pieces = p;
    }

    public void reset() {
        data.reset();
        repaint();
    }

    public void paintComponent(Graphics g) {
        board.update(g,getWidth(), getHeight());
        pieces.update(g,data);
    }

    public void doLayout(Graphics g) {
        revalidate();
    }
}
