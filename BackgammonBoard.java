import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.geom.Path2D;
import java.awt.geom.GeneralPath;
import java.awt.TexturePaint;
import java.awt.image.RecaleOp;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;

public BackgammonBoard implements Board {
    BufferedImage wood;
    float leftMargin, rightMargin, topMargin, bottomMargin, checkerDiameter, barWidth;
    int top, bottom, left, right, dia, bar;

    private void loadImages() {
        try {
            wood = ImageIO.read(getClass().getResource("/assets/wood.png"));
        } catch (IOException e) {
            System.out.println("Error loading Images" + e);
            System.exit(1);
        }
    }

    public BackgammonBoard(float l, float r, float t, float bo, float d, float b) {
        leftMargin = l;
        rightMargin = r;
        topMargin = t;
        bottomMargin = bo;
        checkerDiameter = d;
        barWidth = b;
        loadImages();
    }

    private Point getCheckerCoord(int pos, int count) {
        int safePos = (pos > 12 ? pos - 12 : pos);
        int X = left + safePos*dia;
        if(safePos > 6) X += bar;
        int Y;
        if(pos > 12) Y = height - bottom - (count*dia);
        else Y = top + ((count-1)*dia);

        if(pos == 0) {
            X = left + (dia*5) + (dia/2) + (bar/2);
            Y = height/2 - ((count-1)*dia);
        } else if(pos == 26) {
            X = left/2 - (dia/2);
        } else if(pos == 25) {
            X = right/2 + (dia/2);
        }
        return new Point(X,Y);

    }

    private void drawSpike(Graphics2D g, Color color, int position) {
        Path2D path = new GeneralPath();
        Point base = position < 13 ? getCheckerCoord(position,0) : getCheckerCoord(position,-1);
        path.moveTo(base.getX(),base.getY());
        path.lineTo(base.getX()+dia,base.getY());
        Point tip = position < 13 ? getCheckerCoord(position,5) : getCheckerCoord(position,4);
        path.lineTo(tip.getX()+(dia/2),tip.getY());
        path.lineTo(base.getX(),base.getY());
        path.closePath();
        g.setStroke(new BasicStroke(2));
        g.setColor(color);
        g.fill(path);
    }

    private void updateMargins(int width, int height) {
        left = width * leftMargin;
        right = width * rightMargin;
        top = height * topMargin;
        bottom = height * bottomMargin;
        dia = width*checkerDiameter;
        bar = width*barWidth;
    }
    
    public void update(Graphics oldg, int width, int height) {
        updateMargins(width, height);
        Graphics2D g = (Graphics2D) oldg;

        g.drawImage(wood, 0, 0, width, height, null);
        double insetX = (leftMargin*3)/4;
        double insetY = rightMargin/8;
        Shape inset = new RoundRectangle2D.Double(insetX,insetY,width-insetX*2,height-insetY*2,insetX/4,insetX/4);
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
}
