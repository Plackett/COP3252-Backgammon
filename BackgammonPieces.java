import java.awt.Point;
import java.awt.Graphics;
import java.awt.image.ImageObserver;

public class BackgammonPieces implements Pieces {
    public BackgammonPieces() {
    
    }

    public void update(Graphics g, GameData d, BoardUtility geom, ImageObserver eyes) {
        BackgammonUtility util = (BackgammonUtility) geom;
        BackgammonGameData data = (BackgammonGameData) d;
        for(Checker c : data.getCheckers()) {
            for(int i = 0; i < c.getCount(); ++i){
                Point dest = util.getCheckerCoord(c.getPosition(),i);
                g.drawImage(c.getColor() == 0 ? util.getImage(1) : util.getImage(2),(int) dest.getX(), (int) dest.getY(),util.getDiameter(),util.getDiameter(),eyes);
            }
        }
    }    
}
