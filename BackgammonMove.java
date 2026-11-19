public class BackgammonMove implements Move {
    int src,dst;

    public BackgammonMove(int s, int d) {
        src = s;
        dst = d;
    }

    public void play(GameData old) {
        BackgammonGameData data = (BackgammonGameData) old;
        data.move(src,dst);
    }
}
