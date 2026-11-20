import java.util.List;
import java.util.ArrayList;
import java.awt.Point;

class HumanPlayer implements Player {
    private int color;
    private int selected = -1;

    public HumanPlayer(int c) {
        color = c;
    }

    public void handleClick(GameData old, BoardUtility oldgeom, Point p) {
        BackgammonGameData data = (BackgammonGameData) old;
        BackgammonUtility geom = (BackgammonUtility) oldgeom;

        if(!data.hasRolled()) return;

        int position = geom.getPositionAt(p);

        if(position < 0) return;

        if(selected == -1) {
            // this is duplicated code I know
            if(data.getLegalMoveStarts(color).contains(position)) {
                selected = position;
            }
            return;
        }

        if(data.getLegalMoveStarts(color).contains(position)) {
            selected = position;
            return;
        }

        List<Integer> dests = data.getLegalMoveEnds(selected);

        if(dests.contains(position)) {
            if(data.makeMove(selected,position)) selected = -1;
        } else {
            selected = -1;
        }
    }

    public boolean handleAction(GameData old, PlayerAction action) {
        BackgammonGameData data = (BackgammonGameData) old;

        switch(action) {
        case ROLL:
            selected = -1;
            data.rollDice(color);
            break;
        case UNDO:
            selected = -1;
            data.undoLastMove();
            break;
        case END:
            if(data.canEndTurn(color)) {
                selected = -1;
                data.endTurn();
                return true;
            }
            break;
        case DOUBLE:
            // TODO: implement doubling cube :)
            break;
        }

        return false;
    }

    public int getSelected() {
        return selected;
    }
}
