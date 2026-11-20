public abstract interface Move {
    public void play(GameData old);
    public void undo(GameData old);
}
