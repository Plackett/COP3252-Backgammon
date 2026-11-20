import java.awt.Graphics;
import java.awt.Point;
import java.util.List;
import java.util.ArrayList;
import java.util.Set;
import java.util.HashSet;
import java.util.Random;

public class BackgammonGameData implements GameData {
    private List<Checker> checkers = new ArrayList<Checker>();
    private List<Integer> remainingDice = new ArrayList<Integer>();
    private List<Move> moveHistory = new ArrayList<Move>();

    private Random random = new Random();

    private int[] lastRoll;
    private boolean rolled = false;

    public boolean hasRolled() {
        return rolled;
    }

    public void rollDice(int player) {
        if(rolled || getWinner() != 0) return;

        int first = random.nextInt(6) + 1;
        int second = random.nextInt(6) + 1;

        lastRoll = new int[] {first,second};

        remainingDice.clear();

        // snake eyes
        if(first == second) {
            for(int i = 0; i < 4; ++i) remainingDice.add(first);
        } else {
            remainingDice.add(first);
            remainingDice.add(second);
        }

        rolled = true;
    }

    public List<Integer> getRemaining() {
        return remainingDice;
    }

    private static class Snapshot {
        Checker[] checkersBackup = new Checker[28];
        List<Integer> rolls;

        public Snapshot(BackgammonGameData data) {
            for(int i = 0; i < data.getCheckers().size(); ++i) {
                checkersBackup[i] = data.getCheckers().get(i);
            }

            rolls = new ArrayList<Integer>(data.getRemaining());
        }
    }

    private List<Snapshot> undoHistory = new ArrayList<Snapshot>();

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

    private boolean isBlocked(int pos, int player) {
        Checker c = checkers.get(pos);

        return c.getCount() >= 2 && c.getColor() != player;
    }

    private boolean canBearOff(int player) {
        for(Checker c : checkers) {
            if(c.getCount() == 0 || c.getColor() != player) continue;

            if(c.getPosition() == 0 || c.getPosition() == 27) return false;

            if(player == 0 && c.getPosition() < 19) return false;

            if(player == 1 && c.getPosition() > 6) return false;
        }

        return true;
    }

    // only works for final 6 spaces
    private boolean hasCheckerBehind(int start, int color) {
        for(Checker c : checkers) {
            if(c.getCount() == 0 || c.getColor() != color) continue;

            if(color == 0 && c.getPosition() < start) return true;
            if(color == 1 && c.getPosition() > start) return true;
        }

        return false;
    }

    private int getDestination(int start, int roll, int player) {
        if(start == 0) {
            return roll;
        } else if(start == 27) {
            return 25 - roll;
        }

        if(player == 0) {
            int dest = start + roll;

            // trying to take piece off board
            if(dest > 24) {
                if(!canBearOff(player)) return -1;
                if(hasCheckerBehind(start,player)) return -1;
                return 25;
            }

            return dest;
        }

        int dest = start - roll;

        if(dest < 1) {
            if(!canBearOff(player)) return -1;
            if(hasCheckerBehind(start,player)) return -1;
            return 26;
        }

        return dest;
    }

    private boolean canMove(int start, int roll, int player) {
        if(start < 0 || start > 24) return false;

        Checker src = checkers.get(start);

        if(src.getCount() == 0 || src.getColor() != player) return false;

        if(player == 0) {
            if(start != 0 && checkers.get(0).getCount() > 0) return false;
        } else {
            if(start != 27 && checkers.get(27).getCount() > 0) return false;
        }

        int dest = getDestination(start,roll,player);

        if(dest < 0 || dest > 26) return false;
        if(dest == 25 || dest == 26) return false;

        return !isBlocked(dest,player);
    }

    public int getWinner() {
        int white = checkers.get(25).getCount();
        int black = checkers.get(26).getCount();

        if(white == 15) return -1;
        if(black == 15) return 1;

        return 0;
    }

    public List<Integer> getLegalMoveStarts(int player) {
        List<Integer> result = new ArrayList<Integer>();

        for(int i = 0; i <= 27; ++i) {
            for(int roll : remainingDice) {
                if(canMove(i,roll,player)) {
                    if(!result.contains(i)) result.add(i);
                }
            }
        }

        return result;
    }

    public List<Integer> getLegalMoveEnds(int start) {
        List<Integer> result = new ArrayList<Integer>();
        int player = checkers.get(start).getColor();


        for(int roll : remainingDice) {
            if(!canMove(start,roll,player)) continue;

            int dest = getDestination(start,roll,player);

            if(!result.contains(dest)) result.add(dest);
        }

        return result;
    }

    public boolean makeMove(int start, int end) {
        if(!getLegalMoveEnds(start).contains(end)) return false;

        int usedRoll = -1;

        for(int roll : remainingDice) {
            if(getDestination(start,roll, checkers.get(start).getColor()) == end) usedRoll = roll;
            break;
        }

        undoHistory.add(new Snapshot(this));

        BackgammonMove move = new BackgammonMove(start,end,usedRoll);

        move.play(this);
        moveHistory.add(move);

        return true;
    }

    public void executeMove(BackgammonMove move) {
        Checker src = checkers.get(move.getSrc());
        Checker dst = checkers.get(move.getDest());

        int color = src.getColor();

        src.setCount(src.getCount()-1);

        if(move.getDest() <= 27) {
            if(dst.getCount() == 1 && dst.getColor() != color) {
                dst.setCount(0);
                int target = 0;
                if(dst.getColor() == 1) target = 27;
                checkers.get(target).setColor(dst.getColor());
                checkers.get(target).setCount(checkers.get(target).getCount()+1);
            }

            dst.setColor(color);
            dst.setCount(dst.getCount()+1);
        }

        remainingDice.remove(Integer.valueOf(move.getRoll()));
    }

    public void undoLastMove() {
        if(undoHistory.isEmpty()) return;

        Snapshot s = undoHistory.remove(undoHistory.size()-1);

        for(int i = 0; i <= 27; i++) {
            checkers.set(i,s.checkersBackup[i]);
        }

        remainingDice = new ArrayList<Integer>(s.rolls);

        if(!undoHistory.isEmpty()) {
            undoHistory.remove(undoHistory.size()-1);
        }
    }

    public boolean canEndTurn(int player) {
        return rolled && getLegalMoveStarts(player).isEmpty();
    }

    public boolean canUndo() {
        return !undoHistory.isEmpty();
    }

    // resets the checkers to their starting state
    public void reset() {
        checkers.clear();
        remainingDice.clear();
        undoHistory.clear();
        moveHistory.clear();

        for(int i = 0; i <= 27; ++i) {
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

    public void endTurn() {
        remainingDice.clear();
        rolled = false;
        lastRoll = null;
        moveHistory.clear();
        undoHistory.clear();
    }

    public List<Checker> getCheckers() {
        return checkers;
    }
}
