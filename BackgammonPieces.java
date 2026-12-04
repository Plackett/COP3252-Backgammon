import java.awt.Point;
import java.awt.Graphics;
import java.awt.image.ImageObserver;
import java.awt.Graphics2D;
import java.util.Set;
import java.awt.geom.Point2D;
import java.awt.Color;
import java.awt.RadialGradientPaint;
import java.awt.GradientPaint;
import java.util.List;
import java.awt.image.BufferedImage;
import java.awt.Font;

public class BackgammonPieces implements Pieces {
    private static final int DICE = 100;

    public BackgammonPieces() {

    }

    public void update(Graphics gold, GameData d, BoardUtility geom, ImageObserver eyes) {
        Graphics2D g = (Graphics2D) gold;

        // cast the generic interfaces to their Backgammon implementations
        BackgammonUtility util = (BackgammonUtility) geom;
        BackgammonGameData data = (BackgammonGameData) d;

        Set<Integer> legalStarts = data.getLegalMoveStarts();
        Set<Integer> legalEnds = data.getLegalMoveEnds();

        //System.out.println(legalStarts.toString() + " " + legalEnds.toString());

        int diameter = util.getDiameter();
        float radius = diameter/2.0f;

        // draws all the checkers onto the screen
        for(Checker c : data.getCheckers()) {
            int max = c.getCount()-1;

            for(int i = 0; i < c.getCount(); ++i) {
                Point dest = util.getCheckerCoord(c.getPosition(),i);

                // only change to numbers if it is a checker between 1-24 not the bar checkers or the beared off checkers
                if(c.getPosition() < 25 && c.getPosition() >= 1 && c.getPosition() < 13 ? dest.getY() > util.getHeight()/2.0 : dest.getY() < util.getHeight()/2.0) {
                    max = Math.max(0,i-1);
                    break;
                }

                g.drawImage(c.getColor() == 0 ? util.getImage(1) : util.getImage(2),(int) dest.getX(), (int) dest.getY(),util.getDiameter(),util.getDiameter(),eyes);
            }

            // display number if count is greater than screen height
            if(max != c.getCount()-1) {
                Point dest = util.getCheckerCoord(c.getPosition(),0);
                g.setFont(new Font(Font.MONOSPACED,Font.PLAIN, diameter));
                g.setColor(Color.BLACK);
                g.drawString(String.valueOf(c.getCount()),(int) dest.getX(),(int)dest.getY());
            }

            if(legalStarts.contains(c.getPosition()) || c.getPosition() == data.getSelected()) {
                Point dest = util.getCheckerCoord(c.getPosition(),max);

                float centerX = (float)dest.getX() + radius;
                float centerY = (float)dest.getY() + radius;

                g.setPaint(new RadialGradientPaint(
                               new Point2D.Float(centerX, centerY),
                               radius,
                               new float[] {0.0f, 1.0f},
                               new Color[] {
                                   new Color(255, 220, 0, 180),
                                   new Color(255, 220, 0, 0)
                               }
                           ));

                g.fillOval((int)dest.getX(),(int)dest.getY(),diameter,diameter);
            }

            if(legalEnds.contains(c.getPosition())) {
                int bottom = -1;
                if(c.getPosition() < 13) {
                    bottom += 1;
                    max += 1;
                }
                Point tip = util.getCheckerCoord(c.getPosition(),5);
                Point base = util.getCheckerCoord(c.getPosition(),bottom);

                float x = (float)tip.getX() + radius;
                float y1 = (float)base.getY();
                float y2 = (float)tip.getY();

                // this should not happen but just in case check for zero height
                if(y1 == y2) y2 += diameter;

                g.setPaint(new GradientPaint(
                               x, y1,
                               new Color(255, 220, 0, 180),
                               x, y2,
                               new Color(255, 220, 0, 0)
                           ));

                g.fillRect(
                    (int)tip.getX(),
                    Math.min((int)base.getY(),(int)tip.getY()),
                    diameter,
                    Math.abs((int)tip.getY()-(int)base.getY())
                );

            }
        }

        List<Integer> dice = data.getAllDice();
        List<Boolean> availableDice = data.getAvailableDice();

        int diceStart = util.getWidth()/2 - ((dice.size()*(util.getDice()+util.getDiceMargin())-util.getDiceMargin())/2);

        for(int i = 0; i < dice.size(); ++i) {
            BufferedImage img = availableDice.get(i) == true ? util.getImage(3) : util.getImage(4);

            BufferedImage sprite = img.getSubimage(DICE*(dice.get(i)-1),0,DICE,DICE);

            g.drawImage(sprite, diceStart + (util.getDice()+util.getDiceMargin())*i,util.getHeight()/2-util.getDice()/2,util.getDice(),util.getDice(),eyes);
        }

    }
}
