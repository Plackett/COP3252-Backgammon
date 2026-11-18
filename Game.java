import javax.swing.JPanel;
import java.util.Graphics;

/**
 *  This class holds a board and pieces and gameData and manages a game
 */
public Game extends JPanel {
    Board board;
    BoardGeometry geom;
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
        geom = new BoardGeometry(getWidth(),getHeight());
        board.update(g,geom);
        pieces.update(g,data, geom);
    }

    public void doLayout(Graphics g) {
        revalidate();
    }
}
