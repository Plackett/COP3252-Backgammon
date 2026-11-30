import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Color;
import java.awt.Shape;
import java.awt.geom.RoundRectangle2D;
import java.awt.Rectangle;
import java.awt.geom.Path2D;
import java.awt.geom.GeneralPath;
import java.awt.BasicStroke;
import java.awt.TexturePaint;
import java.awt.image.RescaleOp;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import java.awt.image.ImageObserver;

public class BackgammonBoard implements Board {

    public BackgammonBoard() {
        
    }
    
    private void drawSpike(Graphics2D g, BackgammonUtility geom, Color color, int position) {
        Path2D path = new GeneralPath();
        Point base = position < 13 ? geom.getCheckerCoord(position,0) : geom.getCheckerCoord(position,-1);
        path.moveTo(base.getX(),base.getY());
        path.lineTo(base.getX()+geom.getDiameter(),base.getY());
        Point tip = position < 13 ? geom.getCheckerCoord(position,5) : geom.getCheckerCoord(position,4);
        path.lineTo(tip.getX()+(geom.getDiameter()/2),tip.getY());
        path.lineTo(base.getX(),base.getY());
        path.closePath();
        g.setStroke(new BasicStroke(2));
        g.setColor(color);
        g.fill(path);
    }
    
    public void update(Graphics oldg, BoardUtility oldgeom, ImageObserver eyes) {
        BackgammonUtility geom = (BackgammonUtility) oldgeom;

        int width = geom.getWidth();
        int height = geom.getHeight();
        int leftMargin = geom.getLeft();
        int rightMargin = geom.getRight();

        Graphics2D g = (Graphics2D) oldg;

        g.drawImage(geom.getImage(0), 0, 0, width, height, eyes);
        double insetX = (leftMargin*3)/4;
        double insetY = rightMargin/8;
        Shape inset = new RoundRectangle2D.Double(insetX,insetY,width/2-geom.getBar()/4-insetX,height-insetY*2,insetX/4,insetX/4);
	Shape inset2 = new RoundRectangle2D.Double(width/2+geom.getBar()/4,insetY,width/2-geom.getBar()/4-insetX,height-insetY*2,insetX/4,insetX/4);
        g.setColor(new Color(0.851f,0.741f,0.502f,0.4f));
        // float scale factor, float offset, RenderingHints hints
        RescaleOp lightener = new RescaleOp(1.3f, 30, null);
        BufferedImage lightWood = lightener.filter(geom.getImage(0),null);
        g.setPaint(new TexturePaint(lightWood,new Rectangle(0,0,1920,1080)));
        g.fill(inset);
	g.fill(inset2);
        for(int i = 1; i < 25; ++i) {
            Color c = i % 2 == 0 ? new Color(1f,1f,1f,0.5f) : new Color(0f,0f,0f,0.5f);
            drawSpike(g,geom,c,i);
        }
    }
}
