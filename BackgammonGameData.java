import java.awt.Graphics;
import java.awt.Point;
import java.util.List;
import java.util.ArrayList;
import java.util.Integer;
import java.util.Set;
import java.util.HashSet;

public class BackgammonGameData implements GameData {
    private List<Checker> checkers = new ArrayList<Checker>();

    // adds specified number of checkers of color to position
    // input array must be divisible by 3
    // where each 3 values is color, position, and count
    private void addCheckers(int... input) {
        if(input.length % 3 != 0) throw new IllegalArgumentException("Input array must be divisible by 3"
                                                                        );
        for(int i = 0; i < input.length; i += 3) {
            checkers.get(input[i+1]).setColor(input[i]);
            checkers.get(input[i+1]).setCount(input[i+2]);
        }
    }

    public void move(int start, int end) {
        Checker target = checkers.get(start);

        if(target.getCount() > 0) {
            target.setCount(target.getCount()-1);
            Checker dest = checkers.get(end);
            if(dest.getColor() == target.getColor()) {
                dest.setCount(dest.getCount()+1);
            }
            dest.setColor(target.getColor());
        }
    }

    public int getWinner() {
        boolean blackWon = true;
        boolean whiteWon = true;

        for(Checker c : checkers) {
            if(c.getCount() == 0) continue;
            if(c.getColor() == 0 && c.getPosition() != 25) whiteWon = false;
            if(c.getColor() == 1 && c.getPosition() != 26) blackWon = false;
        }

        return whiteWon ? blackWon ? 1 : -1 : 0;
    }

    private List<Integer> getLegalMoveStarts(List<Integer> rolls, int player) {
        boolean canTakePiecesOff = true;
        boolean piecesOnBar = false;
        List<Integer> result = new ArrayList<Integer>();

        for(Checker c : checkers) {
            if(c.getCount() == 0 || c.getColor() != player) continue;
            if(c.getPosition() == 0) piecesOnBar = true;
            if(player == 0) {
                if(c.getPosition() != 25 && (c.getPosition() < 7 || c.getPosition() > 12)) canTakePiecesOff = false;
            } else {
                if(c.getPosition() < 19) canTakePiecesOff = false;
            }
        }

        Set<Integer> uniqueRolls = new HashSet<Integer>();

        for(int roll : rolls) {
            uniqueRolls.add(roll);
        }

        for(Checker c : checkers) {
            if(c.getCount() == 0 || c.getColor() != player) continue;
            for(int roll : uniqueRolls) {
                int dest = c.getPosition()+roll;
                if(player == 0 && dest > 24) dest = 25;
                if(player == 1 && dest > 24) dest = 26;
                Checker target = checkers.get(dest);
                if(dest > 24 && !canTakePiecesOff) continue;
                if(piecesOnBar) {
                    if(player == 0 && (dest < 7 || dest > 12)) continue;
                    if(player == 1 && dest > 18) continue;
                }
                if(target.getCount() <= 1 || target.getColor() == player) result.add(dest);
            }
        }

        return result;
    }

    private List<Integer> getLegalMoveEnds(List<Integer> rolls, int start) {
        List<Integer> result = new ArrayList<Integer>();

        for(int roll : rolls) {
            int dest = start + roll;
            Checker c = checkers.get(dest);

            if(c.getCount() <= 1 || c.getColor() == checkers.get(start).getColor()) result.add(dest);
        }

        return result;
    }

    // resets the checkers to their starting state
    public void reset() {
        checkers = new ArrayList<Checker>();

        for(int i = 0; i < 27; ++i) {
            checkers.add(new Checker(i));
        }

        addCheckers(
            0,1,5,
            1,5,3,
            1,7,5,
            0,12,2,
            1,13,5,
            0,17,3,
            0,19,5,
            1,24,2
        );
    }
    

    public BackgammonGameData() {
        reset();
    }

    public BackgammonGameData(List<Move> data) {
        reset();
        for(Move m : data) {
            BackgammonMove move = (BackgammonMove) m;
            move.play(this);
        }
    } 

    public List<Checker> getCheckers() {
        return checkers;
    }
}
