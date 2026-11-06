import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JButton;
import javax.swing.JTextField;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Color;
import java.awt.event.*;
import java.util.Random;
import java.util.ArrayList;
import java.util.List;
import java.lang.IllegalArgumentException;

public class Backgammon {
    public static void main(String[] args) {
        JFrame main = new JFrame();
        main.setDefaultCloseOperation( EXIT_ON_CLOSE );
        BackgammonPanel bp = new BackgammonPanel();
        main.setSize(640,480);
        main.setVisible(true);
    }
}

class BackgammonPanel extends JPanel {

    // These two hashmaps store piece positions
    // the key is position on board
    // the value is number of pieces
    // -1 means outside of board, 0 is on the bar, and from there
    // its top left to top right to bottom left to bottom right (1-24)
    private List<Checker> checkers;

    // horizontal and vertical margins for checker placement
    private int hMargin = 2;
    private int vMargin = 2;

    // width of middle bar (should be greater than diameter of checker)
    private int barWidth = 25;
    private int checkerDiameter = 10;

    // adds specified number of checkers of color to position
    // input array must be divisible by 3
    // where each 3 values is color, position, and count
    private void addCheckers(int... input) {
        if(input.length % 3 != 0) throw new IllegalArgumentException("Input array must be divisible by 3"
                                                                        );

        for(int i = 0; i < input.length-3; i += 3) {
            for(int j = 0; j < input[i+2]; ++j) {
                checkers.add(new Checker(input[i+1], input[i]);
            }
        }
    }

    // resets the checkers to their starting state
    private void resetPositions() {
        checkers = new Vector<Checker>();
        addCheckers(0,1,5,1,5,3,1,7,5,0,12,2,1,13,5,0,17,3,0,19,5,1,24,2);
    }

    // draws all checkers in data
    private void drawCheckers(Graphics2D g) {
        Color color = Color.WHITE;
        for(Checker c : checkers) {
            if(c.getColor() == 0) color = Color.BLACK;
            else color = Color.WHITE;
            g.fillOval(
        }
    }

    public BackgammonPanel() {
        checkers = new ArrayList<Checker>();
        resetPositions();
    }

    public BackgammonPanel(List<Checker> data) {
        checkers = data;
    }

    public paintComponent(Graphics g) {
        Graphics2D gd = (Graphics2D) g;

    }
}
