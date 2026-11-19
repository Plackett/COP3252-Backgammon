import java.awt.Point;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import java.io.IOException;

public class BackgammonUtility implements BoardUtility {
    private int width, height, top, bottom, left, right, dia, bar;
    private BufferedImage[] images = new BufferedImage[3];

    public BackgammonUtility() {
         
    }

    public void update(int w, int h) {
        width = w;
        height = h;
        top = h/8;
        bottom = h/8;
        left = w/6;
        right = w/6;
        bar = w/8;
        dia = (w-left-right-bar) / 12;
        try {
            images[0] = ImageIO.read(getClass().getResource("/assets/wood.png"));
            images[1] = ImageIO.read(getClass().getResource("/assets/white-checker.png"));
            images[2] = ImageIO.read(getClass().getResource("/assets/black-checker.png"));
        } catch (IOException e) {
            System.out.println("Error loading Images: " + e);
            System.exit(1);
        }
    }

    public BufferedImage getImage(int index) {
        if(index >= 0 && index <= 3) {
            return images[index];
        }
        System.out.println("Tried to access image that didn't exist, index: " + index);
        System.exit(1);
        return null;
    }

    public int getDiameter() {
        return dia;
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }

    public int getLeft() {
        return left;
    }

    public int getRight() {
        return right;
    }

    public int getTop() {
        return top;
    }

    public int getBottom() {
        return bottom;
    }

    public int getBar() {
        return bar;
    }

    public Point getCheckerCoord(int pos, int count) {
        int safePos = (pos >= 13 ? pos - 13 : pos - 1);
        int X = left + safePos*dia;
        if(safePos > 5) X += bar;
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
    
}
