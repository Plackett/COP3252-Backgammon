import java.awt.Point;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import java.io.IOException;

public class BackgammonUtility implements BoardUtility {
    private int width, height, top, bottom, left, right, dia, bar, dice, diceMargin;
    private BufferedImage[] images = new BufferedImage[5];

    public BackgammonUtility() {
        try {
            images[0] = ImageIO.read(getClass().getResource("/assets/wood.png"));
            images[1] = ImageIO.read(getClass().getResource("/assets/white-checker.png"));
            images[2] = ImageIO.read(getClass().getResource("/assets/black-checker.png"));
            images[3] = ImageIO.read(getClass().getResource("/assets/dice.png"));
            images[4] = ImageIO.read(getClass().getResource("/assets/unusedDice.png"));
        } catch (IOException e) {
            System.out.println("Error loading Images: " + e);
            System.exit(1);
        }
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
        dice = w/12;
        diceMargin = w/16;
    }

    public BufferedImage getImage(int index) {
        if(index >= 0 && index < images.length) {
            return images[index];
        }

        throw new IllegalArgumentException("Tried to access image that didn't exist, index: " + index);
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

    public int getDice() {
        return dice;
    }

    public int getDiceMargin() {
        return diceMargin;
    }

    public Point getCheckerCoord(int pos, int count) {
        int safePos = (pos >= 13 ? pos - 13 : pos - 1);
        int X = left + safePos*dia;
        if(safePos > 5) X += bar;
        int Y;
        if(pos > 12 && pos < 26) Y = height - bottom - (count*dia);
        else Y = top + ((count-1)*dia);

        if(pos == 0) {
            X = left + (dia*5) + (dia/2) + (bar/2);
            Y = height/2 - ((count-1)*dia);
        } else if(pos == 27) {
            X = left + (dia*5) + (dia/2) + (bar/2);
            Y = height / 2 + ((count-1)*dia);
        } else if(pos == 26) {
            X = width - dia - (dia/2);
        } else if(pos == 25) {
            X = width - dia - (dia/2);
        }
        return new Point(X,Y);

    }

    public int getPositionAt(Point p) {
	if(p.x > width - right) return 25;

        if(p.x < left || p.x > width - right) return -1;

        int x = p.x - left;
        int pointWidth = dia * 6;

        if(x >= pointWidth && x < pointWidth + bar) return 0;

        if(x >= pointWidth + bar) x -= bar;

        int col = x / dia;

        if(col < 0 || col >= 12) return -1;

        if(p.y < height / 2) return col + 1;

        return col + 13;
    }

    public boolean isValidPosition(int pos) {
        return pos >= 0 && pos <= 26;
    }

}
