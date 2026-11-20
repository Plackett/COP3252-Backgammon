import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JLabel;
import javax.swing.JButton;
import javax.swing.JTextField;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Color;
import java.awt.event.*;
import java.awt.Point;
import java.awt.Shape;
import java.awt.geom.Path2D;
import java.awt.geom.GeneralPath;
import java.awt.geom.RoundRectangle2D;
import java.awt.BasicStroke;
import java.awt.Rectangle;
import java.awt.TexturePaint;
import java.awt.GradientPaint;
import java.awt.image.RescaleOp;
import java.awt.image.BufferedImage;
import java.net.URL;
import java.util.Random;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.MissingResourceException;
import java.util.Collections;
import java.lang.IllegalArgumentException;
import java.io.IOException;
import javax.imageio.ImageIO;

public class Backgammon {
    public static void main(String[] args) {
        JFrame main = new JFrame();
        main.setDefaultCloseOperation( JFrame.EXIT_ON_CLOSE );
        Game bp = new Game(new BackgammonBoard(), new BackgammonPieces(), new BackgammonGameData(), new BackgammonUtility(), new HumanPlayer(0), new HumanPlayer(1));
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
    private Map<Integer,List<Integer>> availableMoves;

    // horizontal and vertical margins for checker placement
    private int vMargin = 2;

    private int leftMargin = 50;
    private int rightMargin = 50;
    private int topMargin = 100;
    private int bottomMargin = 100;

    // width of middle bar (should be greater than diameter of checker)
    private int barWidth = 200;
    private int checkerDiameter = 30;

    private List<Integer> rolls = new ArrayList<Integer>();
    private int doubled = -1; // doubling cube status

    private int player = 0;
    private int selected = -1;

    private BufferedImage[] checkerImages = new BufferedImage[2];
    private BufferedImage wood;

    // adds specified number of checkers of color to position
    // input array must be divisible by 3
    // where each 3 values is color, position, and count
    private void addCheckers(int... input) {
        if(input.length % 3 != 0) throw new IllegalArgumentException("Input array must be divisible by 3"
                                                                        );
        for(int i = 0; i < input.length; i += 3) {
            checkers.get(input[i+1]).setColor(input[i]);
            checkers.get(input[i+1]).setCount(input[i+2]);
        }
    }

    // resets the checkers to their starting state
    private void resetPositions() {
        checkers = new ArrayList<Checker>();

        for(int i = 0; i < 27; ++i) {
            checkers.add(new Checker(i));
        }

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

    Point getCheckerCoord(int pos, int count) {
        int safePos = (pos > 12 ? pos - 13 : pos - 1);
        int X = leftMargin + safePos * checkerDiameter;
        if(pos > 12 ? pos > 18 : pos > 6) X += barWidth;
        int Y;
        if(pos > 12) Y = getHeight() - bottomMargin - (count*checkerDiameter);
        else Y = topMargin + ((count-1)*checkerDiameter);
        // bar checkers
        if(pos == 0) {
            // bar checkers are positioned at the center of the board but must subtract checker radius to center them
            // To be centered vertically the count must be inputted to move them up and down on the bar
            X = leftMargin + (checkerDiameter*5) + (checkerDiameter/2) + (barWidth / 2);
            Y = getHeight()/2 - ((count-1)*checkerDiameter);
        } else if(pos == 26) {
            X = leftMargin/2 - (checkerDiameter/2);
        } else if(pos == 25) {
            X = rightMargin/2 + (checkerDiameter/2);
        }
        return new Point(X,Y);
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
            for(int i = 0; i < c.getCount(); ++i) {
                Point pos = getCheckerCoord(c.getPosition(),i);
                if(c.getPosition() > 0 && c.getPosition() < 13 ? pos.getY() > bottomMargin + (getHeight() - bottomMargin)/2 : pos.getY() < bottomMargin + (getHeight() - bottomMargin)/2) {
                    g.drawString(String.valueOf(c.getCount()),(int) pos.getX(),(int) getCheckerCoord(c.getPosition(),-1).getY());
                    break;
                }
                g.drawImage(img, (int) pos.getX(), (int) pos.getY(), checkerDiameter, checkerDiameter, this);
            }
        }
    }

    private List<Integer> getDestination(Checker piece, List<Integer> distances) {
        List<Integer> result = new ArrayList<Integer>();
        if(piece.getPosition() == 25 || piece.getPosition() == 26) return result;
        for(int distance : distances)
        {
            // white moves counter clockwise, black opposite
            if(piece.getColor() == 0)
            {
                if(piece.getPosition() == 0) {
                    result.add(distance+6);
                } else if(piece.getPosition() < 12) {
                    int temp = piece.getPosition() - distance;
                    if(temp < 1) temp = (12 - temp) + 1;
                    if(temp > 25) result.add(25);
                    else result.add(temp);
                } else {
                    int temp = piece.getPosition() + distance;
                    if(temp > 25) result.add(25);
                    else result.add(temp);
                }
            } else {
                if(piece.getPosition() == 0) {
                    result.add(distance+18);
                } else if(piece.getPosition() > 12) {
                    int temp = piece.getPosition() - distance;
                    if(temp < 13) temp = (12 - temp) + 1;
                    if(temp > 12) result.add(26);
                    else result.add(temp);
                } else {
                    int temp = piece.getPosition() + distance;
                    if(temp > 12) result.add(26);
                    result.add(temp);
                }
            }

        }
        return result;
    }

    private void updateAvailableMoves() {
        availableMoves = new HashMap<Integer,List<Integer>>();
        boolean escapeCondition = true;
        boolean barCondition = false;
        for(Checker c : checkers) {
            if(c.getCount() == 0) continue;
            if(player == 0 && c.getColor() == 0 && c.getPosition() < 19) escapeCondition = false;
            if(player == 1 && c.getColor() == 1 && c.getPosition() > 6) escapeCondition = false;
            if(player == 0 && c.getColor() == 0 && c.getPosition() == 0) barCondition = true;
            if(player == 1 && c.getColor() == 1 && c.getPosition() == 0) barCondition = true;
        }

        for(Checker c : checkers) {
            if(c.getCount() == 0 || c.getColor() != player) continue;
            List<Integer> dests = getDestination(c,rolls);
            for(int dest : dests) {
                if(!escapeCondition && (dest == 26 || dest == 25)) continue;
                if(checkers.get(dest).getCount() > 1 && checkers.get(dest).getColor() != c.getColor()) continue;
                if(barCondition && c.getPosition() != 0) continue;
                if(availableMoves.containsKey(c.getPosition())) availableMoves.get(c.getPosition()).add(dest);
                else {
                    List<Integer> newList = new ArrayList<Integer>();
                    newList.add(dest);
                    availableMoves.put(c.getPosition(),newList);
                }
            }
        }
    }

    private void drawAvailableMoves(Graphics2D g) {
        updateAvailableMoves();
        System.out.println("Available Moves: " + availableMoves.toString());
        if(selected == -1) {
            for(int i = 1; i < 24; i++) {
                if(availableMoves.containsKey(i)) {
                    Point pos = getCheckerCoord(i,i < 13 ? 0 : 4);
                    // TODO: fix gradient for indexes >= 13
                    GradientPaint gradient = i < 13 ? new GradientPaint(
                                                 0.0f,
                                                 0.0f,
                                                 new Color(255,255,0,255/2),
                                                 0.0f,
                                                 (float) checkerDiameter*5,
                                                 new Color(255,255,0,0)) : new GradientPaint(
                                                 0.0f,
                                                 0.0f,
                                                 new Color(255,255,0,0),
                                                 0.0f,
                                                 (float) checkerDiameter*5,
                                                 new Color(255,255,0,255/2)
                                             );
                    g.setPaint(gradient);
                    g.fillRect((int) pos.getX(),(int) pos.getY(),checkerDiameter,checkerDiameter*5);
                }
            }
        } else {
            Point pos = getCheckerCoord(selected,checkers.get(selected).getCount());
            g.setColor(Color.YELLOW);
            g.fillRect((int) pos.getX(),(int) pos.getY(), checkerDiameter, checkerDiameter);
            for(int move : availableMoves.get(selected)) {
                pos = getCheckerCoord(move,checkers.get(move).getCount()+1);
                g.setColor(Color.ORANGE);
                g.fillRect((int) pos.getX(), (int) pos.getY(), checkerDiameter, checkerDiameter);
            }
        }
    }

    private void drawSpike(Graphics2D g, Color color, int position) {
        Path2D path = new GeneralPath();
        Point base = position < 13 ? getCheckerCoord(position,0) : getCheckerCoord(position,-1);
        path.moveTo(base.getX(),base.getY());
        path.lineTo(base.getX()+checkerDiameter,base.getY());
        Point tip = position < 13 ? getCheckerCoord(position,5) : getCheckerCoord(position,4);
        path.lineTo(tip.getX()+(checkerDiameter/2),tip.getY());
        path.lineTo(base.getX(),base.getY());
        path.closePath();
        g.setStroke(new BasicStroke(2));
        g.setColor(color);
        g.fill(path);
    }

    private void drawBackground(Graphics2D g) {
        g.drawImage(wood,0,0,getWidth(),getHeight(),this);
        double insetX = (leftMargin*3)/4;
        double insetY = rightMargin/8;
        Shape inset = new RoundRectangle2D.Double(insetX,insetY,getWidth()-insetX*2,getHeight()-insetY*2,insetX/4,insetX/4);
        g.setColor(new Color(0.851f,0.741f,0.502f,0.4f));
        // float scale factor, float offset, RenderingHints hints
        RescaleOp lightener = new RescaleOp(1.3f, 30, null);
        BufferedImage lightWood = lightener.filter(wood,null);
        g.setPaint(new TexturePaint(lightWood,new Rectangle(0,0,1920,1080)));
        g.fill(inset);
        for(int i = 1; i < 25; ++i) {
            Color c = i % 2 == 0 ? new Color(1f,1f,1f,0.5f) : new Color(0f,0f,0f,0.5f);
            drawSpike(g,c,i);
        }
    }

    private void loadImages() {
        try {
            URL temp = Backgammon.class.getResource("/assets/white-checker.png");
            checkerImages[0] = ImageIO.read(temp);
            temp = Backgammon.class.getResource("/assets/black-checker.png");
            checkerImages[1] = ImageIO.read(temp);
            temp = Backgammon.class.getResource("/assets/wood.png");
            wood = ImageIO.read(temp);
        } catch (IOException e) {
            System.out.println("Error loading Images" + e);
            System.exit(1);
        }
    }

    private void drawRolls(Graphics2D g) {
        int x = getWidth()/2;
        int y = getHeight()/2;

        g.drawString(Integer.toString(rolls.get(0))+" "+Integer.toString(rolls.get(1)),x,y);
    }

    private void drawDoubling(Graphics2D g) {

    }

    public BackgammonPanel() {
        checkers = new ArrayList<Checker>();
        resetPositions();
        loadImages();
        rolls.add(2);
        rolls.add(5);
    }

    public BackgammonPanel(List<Checker> data) {
        checkers = data;
        loadImages();
    }

    public void paintComponent(Graphics g) {
        Graphics2D gd = (Graphics2D) g;
        drawBackground(gd);
        drawCheckers(gd);
        drawAvailableMoves(gd);
        drawRolls(gd);
        if(doubled != -1) {
            drawDoubling(gd);
        }
    }

    public void doLayout() {
        // by default leftMargin and rightMargin is 1/6 the width
        // bar is 1/8 and checker Diameter is dividing the remaining screen space by 12
        // top and bottom margin are 1/8 the height
        int width = getWidth();
        leftMargin = width/6;
        rightMargin = width/6;
        barWidth = width/8;
        checkerDiameter = (width - leftMargin - rightMargin - barWidth)/12;

        int height = getHeight();
        topMargin = height/8;
        bottomMargin = height/8;

        revalidate();
    }
}
