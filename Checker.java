public class Checker {
    private int color;
    private int position;
    private int count = 1;

    public Checker(int col, int pos, int cnt) {
        color = col;
        position = pos;
        count = cnt;
    }

    public Checker(int pos) {
        position = pos;
        color = -1;
        count = 0;
    }

    // getters
    public int getColor() {
        return color;
    }

    public int getPosition() {
        return position;
    }

    public int getCount() {
        return count;
    }

    // mutators
    public void setPosition(int pos) {
        position = pos;
    }

    public void setColor(int col) {
        color = col;
    }

    public void setCount(int cnt) {
        count = cnt;
    }
}
