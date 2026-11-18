import java.awt.Graphics;
import java.awt.image.ImageObserver;

public abstract interface Board { 
    public void update(Graphics g, BoardUtility geom, ImageObserver eyes);
}
