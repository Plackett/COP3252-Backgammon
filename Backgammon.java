import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JLabel;
import javax.swing.JButton;
import javax.swing.JTextField;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Color;
import java.awt.event.*;
import java.net.URL;
import java.util.Random;
import java.util.ArrayList;
import java.util.List;
import java.util.MissingResourceException;
import java.lang.IllegalArgumentException;
import java.io.IOException;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;

public class Backgammon {
    public static void main(String[] args) {
        JFrame main = new JFrame();
        main.setDefaultCloseOperation( JFrame.EXIT_ON_CLOSE );
        BackgammonPanel bp = new BackgammonPanel();
        main.add(bp);
        main.setSize(640,480);
        main.setVisible(true);
    }
}

class BackgammonPanel extends JPanel {

    // this list stores piece positions
    // Checker class stores color, position, and count
    // -1 means outside of board, 0 is on the bar, and from there
    // its top left to top right to bottom left to bottom right (1-24)
    private List<Checker> checkers;

    // horizontal and vertical margins for checker placement
    private int hMargin = 20;
    private int vMargin = 2;

    private int leftMargin = 50;
    private int topMargin = 100;

    // width of middle bar (should be greater than diameter of checker)
    private int barWidth = 200;
    private int checkerDiameter = 15;

    private BufferedImage[] checkerImages = new BufferedImage[2];

    // adds specified number of checkers of color to position
    // input array must be divisible by 3
    // where each 3 values is color, position, and count
    private void addCheckers(int... input) {
        if(input.length % 3 != 0) throw new IllegalArgumentException("Input array must be divisible by 3"
                                                                        );

        for(int i = 0; i < input.length; i += 3) {
            checkers.add(new Checker(input[i],input[i+1], input[i+2]));
        }
    }

    // resets the checkers to their starting state
    private void resetPositions() {
        checkers = new ArrayList<Checker>();
        addCheckers(
            0,1,5,
            1,5,3,
            1,7,5,
            0,12,2,
            1,13,5,
            0,17,3,
            0,19,5,
            1,24,2
        );
    }

    // draws all checkers in data
    private void drawCheckers(Graphics2D g) throws MissingResourceException {
        for(Checker c : checkers) {
            BufferedImage img = checkerImages[c.getColor()];
            if(img == null) {
                String path = "/assets/";
                if(c.getColor() == 0) path.concat("white-checker");
                else path.concat("black-checker");
                path.concat(".png");
                throw new MissingResourceException("Missing Checker Texture", Backgammon.class.getName(), path);
            }
            if(c.getPosition() == 0 || c.getPosition() == -1) continue;
            for(int i = 0; i < c.getCount(); ++i) {
                int x = leftMargin + (c.getPosition() > 12 ? c.getPosition() - 12 : c.getPosition()) * hMargin;
                if (c.getPosition() > 12 ? c.getPosition() > 18 : c.getPosition() > 6) x += barWidth;
                int y = topMargin + (c.getPosition() < 13 ? (i*checkerDiameter) : topMargin*3 - (i*checkerDiameter));
                g.drawImage(img, x, y, checkerDiameter, checkerDiameter, this);
            }
        }
    }

    private void loadImages() {
        try {
            URL temp = Backgammon.class.getResource("/assets/white-checker.png");
            checkerImages[0] = ImageIO.read(temp);
            temp = Backgammon.class.getResource("/assets/black-checker.png");
            checkerImages[1] = ImageIO.read(temp);
        } catch (IOException e) {
            System.out.println("Error loading Images" + e);
            System.exit(1);
        }
    }

    public BackgammonPanel() {
        checkers = new ArrayList<Checker>();
        resetPositions();
        loadImages();
    }

    public BackgammonPanel(List<Checker> data) {
        checkers = data;
        loadImages();
    }

    public void paintComponent(Graphics g) {
        Graphics2D gd = (Graphics2D) g;
        drawCheckers(gd);
    }
}
