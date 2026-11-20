import java.awt.Point;

public abstract interface Player {
    public void handleClick(GameData data, BoardUtility geom, Point point);

    public boolean handleAction(GameData data, PlayerAction action);
}
