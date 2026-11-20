public class BackgammonMove implements Move {
    int src,dst,roll = 0;

    public BackgammonMove(int s, int d) {
        src = s;
        dst = d;
    }

    public BackgammonMove(int s, int d, int r) {
        src = s;
        dst = d;
        roll = r;
    }

    public void play(GameData old) {
        BackgammonGameData data = (BackgammonGameData) old;
        data.executeMove(this);
    }

    public void undo(GameData old) {
        BackgammonGameData data = (BackgammonGameData) old;
        data.undoLastMove();
    }

    public int getSrc() {
        return src;
    }

    public int getDest() {
        return dst;
    }

    public int getRoll() {
        return roll;
    }
}
