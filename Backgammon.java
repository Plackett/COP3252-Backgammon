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
    private List<List<int>> availableMoves = new List<List<int>>();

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

    Point getCheckerCoord(int pos) {
        Point res = new Point();
        int temp = leftMargin + (pos > 12 ? pos - 12 : pos) * hMargin;
        if(pos > 12 ? pos > 18 : pos > 6) temp += barWidth;
        res.x = temp;
        temp = topMargin;
        if(pos > 13) temp += getHeight() - bottomMargin;
        res.y = temp;
        return res;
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
                Point pos = getCheckerCoord(c.getPosition());
                int newY = pos.y + (c.getPosition() < 13 ? (i*checkerDiameter) : -(i*checkerDiameter));
                if(newY > bottomMargin + (getHeight() - topMargin - bottomMargin)/2) {
                    g,drawText(c.getCount(),pos.x,pos.y);
                    break;
                }
                g.drawImage(img, pos.x, newY, checkerDiameter, checkerDiameter, this);
            }
        }
    }

    private List<int> getDestination(Checker... pieces, int... distances) {
        List<int> result = new ArrayList<int>();
        int currentDistance = 0;
        for(Checker piece : pieces) {
            for(int i = 0; i < 3; i++)
            {
                int distance = distances[currentDistance+i];
                 // white moves counter clockwise, black opposite
        if(piece.getColor() == 0)
        {
            if(piece.getPosition() < 12) {
                int temp = piece.getPosition() - distance;
                if(temp < 1) temp = (12 - temp) + 1;
                if(temp > 25) result.add(-1);
                else result.add(temp);
            } else {
                int temp = piece.getPosition() + distance;
                if(temp > 25) result.add(-1);
                else result.add(temp);
            }
        } else {
            if(piece.getPosition() > 12) {
                int temp = piece.getPosition() - distance; 
                if(temp < 13) temp = (12 - temp) + 1; 
                if(temp > 12) result.add(-1);
                else result.add(temp);
            } else {
                int temp = piece.getPosition() + distance;
                if(temp > 12) result.add(-1);
                result.add(temp);
            }
        }

            }
        }
        return result;
    }

    private void updateAvailableMoves(int roll1, int roll2, int player) {
        availableMoves = new ArrayList<ArrayList<int>>(24);
        boolean escapeCondition = true;
        for(Checker c : checkers) {
            if(player == 0 && c.getColor() == 0 && c.getPosition() < 19) escapeCondition = false;
            if(player == 1 && c.getColor() == 1 && c.getPosition() > 6) escapeCondition = false;
        }

        for(Checker c : checkers) {
            List<int> dests = getDestination(c,roll1,c,roll2,c,roll1+roll2);
            for(int dest : dests) {
                if(!escapeCondition && dest == -1) continue;
                availableMoves.get(c.getPosition()).add(dest);
            }
        }
    }

    private void drawAvailableMoves(Graphics2D g, int roll1, int roll2, int player) {
        updateAvailableMoves(roll1,roll2,player);
        for( List<int> moves : availableMoves) {
            for( int move : moves) {
                Point pos = getCheckerCoord(move);
                g.drawRect(pos.x,pos.y,checkerDiameter,200);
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
        drawAvailableMoves(g,5,4,0);
    }
}
