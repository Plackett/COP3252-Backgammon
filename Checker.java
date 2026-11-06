public class Checker {
    private int color;
    private int position;
    private int count = 1;

    public Checker(int col, int pos, int cnt) {
        color = col;
        position = pos;
        count = cnt;
    }

    // getters
    public int getColor() {
        return color;
    };
    public int getPosition() {
        return position;
    };
    public int getCount() {
        return count;
    };
}
