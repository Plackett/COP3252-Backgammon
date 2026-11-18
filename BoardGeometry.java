import java.awt.Point;

public class BoardGeometry {
    private int width, height, top, bottom, left, right, dia, bar;

    public BoardGeometry(int w, int h) {
        width = w;
        height = h;
        top = h/8;
        bottom = h/8;
        left = w/6;
        right = w/6;
        bar = w/8;
        dia = (w-left-right-bar) / 12;
    }

    public Point getCheckerCoord(int pos, int count) {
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
    
}
