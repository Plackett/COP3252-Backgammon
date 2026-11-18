import java.awt.Graphics;
import java.awt.image.ImageObserver;

public abstract interface Pieces {
    public void update(Graphics g, GameData d, BoardUtility geom, ImageObserver yes);
}
