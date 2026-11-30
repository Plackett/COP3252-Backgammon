import java.util.Set;
import java.util.ArrayList;
import java.awt.Point;

class HumanPlayer implements Player {
    private int color;
    private int selected = -1;

    public HumanPlayer(int c) {
        color = c;
    }

    public boolean handleClick(GameData old, BoardUtility oldgeom, Point p) {
        BackgammonGameData data = (BackgammonGameData) old;
        BackgammonUtility geom = (BackgammonUtility) oldgeom;

        if(!data.hasRolled()) return false;

        int position = geom.getPositionAt(p);
	if(position == 25 && color == 1) position = 26;

        if(position < 0) return false;
	if(position == 0 && color == 1) position = 27;

        if(selected == -1) {
            // no longer duplicated code
            if(data.getLegalMoveStarts().contains(position)) {
                selected = position;
                data.setSelected(selected);
            }
            return false;
        }

        Set<Integer> dests = data.getLegalMoveEnds();

        if(dests.contains(position)) {
            if(data.makeMove(selected,position)) {
                selected = -1;
                data.setSelected(-1);
            }
        } else {
            selected = -1;
            data.setSelected(-1);
        }

	return false;
    }

    public boolean handleAction(GameData old, PlayerAction action) {
        BackgammonGameData data = (BackgammonGameData) old;

        switch(action) {
        case ROLL:
            selected = -1;
            data.setSelected(selected);
            data.rollDice(color);
            break;
        case UNDO:
            selected = -1;
            data.setSelected(selected);
            data.undoLastMove();
            break;
        case END:
            if(data.canEndTurn(color)) {
                selected = -1;
                data.setSelected(selected);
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
