import java.util.Set;
import java.util.ArrayList;
import java.awt.Point;
import java.util.Random;
import java.util.Iterator;

class CPUPlayer implements Player {
    private int color;
    private int selected = -1;
    private Random r = new Random();

    public CPUPlayer(int c) {
        color = c;
    }

    public int getRandomElement(Set<Integer> set) {
    	int index = r.nextInt(set.size());
	Iterator<Integer> iter = set.iterator();
	for(int i = 0; i < index; ++i) {
		iter.next();
	}
	return iter.next();
    }

    public boolean handleClick(GameData old, BoardUtility oldgeom, Point p) {
	BackgammonGameData game = (BackgammonGameData) old;

	if(game.canEndTurn(color)) {
		return true;
	}

	if(!game.hasRolled()) game.rollDice(color);

	if(selected == -1) {
		Set<Integer> starts = game.getLegalMoveStarts();
		if(starts.size() > 0) {
			selected = getRandomElement(starts);
			game.setSelected(selected);
		}
	} else {
		Set<Integer> ends = game.getLegalMoveEnds();
		if(ends.size() > 0 && game.makeMove(selected,getRandomElement(ends))) {
			selected = -1;
			game.setSelected(-1);
		}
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
