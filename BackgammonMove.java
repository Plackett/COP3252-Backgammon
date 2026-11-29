public class BackgammonMove implements Move {
    private int src,dst,roll,rollIndex = 0;
    private boolean killed = false;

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

    public void setUndoData(int index, boolean kill) {
        killed = kill;
        rollIndex = index;
    }

    public int getSrc() {
        return src;
    }

    public int getRollIndex() {
        return rollIndex;
    }

    public boolean getKilled() {
        return killed;
    }

    public int getDest() {
        return dst;
    }

    public int getRoll() {
        return roll;
    }
}
