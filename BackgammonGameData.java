import java.awt.Graphics;
import java.awt.Point;
import java.util.List;
import java.util.ArrayList;
import java.util.Set;
import java.util.HashSet;
import java.util.Map;
import java.util.HashMap;
import java.util.Random;

public class BackgammonGameData implements GameData {
    private List<Checker> checkers = new ArrayList<Checker>(); // current state of the checkers in the game
    private List<Integer> remainingDice = new ArrayList<Integer>(); // all of the dice in the current roll
    private List<Boolean> availableDice = new ArrayList<Boolean>(); // same size array as remainingDice that stores true/false for whether a dice has been used
    private List<Move> moveHistory = new ArrayList<Move>(); // array of moves taken in the game for Undo
    private HashMap<Integer,HashSet<Integer>> legalMoves = new HashMap<Integer,HashSet<Integer>>(); // map of starting positions to set of ending positions for legal moves this turn

    private int currentPlayer = 0;
    private int selected = -1;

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
        availableDice.clear();

        // snake eyes
        if(first == second) {
            for(int i = 0; i < 4; ++i) {
                remainingDice.add(first);
                availableDice.add(true);
            }
        } else {
            remainingDice.add(first);
            availableDice.add(true);
            remainingDice.add(second);
            availableDice.add(true);
        }

        rolled = true;

        updateLegalMoves();
    }

    public List<Integer> getRemaining() {
        List<Integer> filtered = new ArrayList<Integer>();

        for(int i = 0; i < availableDice.size(); ++i) {
            if(availableDice.get(i) == true) filtered.add(remainingDice.get(i));
        }

        return filtered;
    }

    public List<Boolean> getAvailableDice() {
        return availableDice;
    }

    public void setSelected(int s) {
        selected = s;
    }

    public int getSelected() {
        return selected;
    }

    public void setPlayer(int p) {
        currentPlayer = p;
    }

    public List<Integer> getAllDice() {
        return remainingDice;
    }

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

    private boolean canBearOff(int player, int start) {
        for(Checker c : checkers) {
            if(c.getCount() == 0 || c.getColor() != player) continue;

            if(c.getPosition() == 0 || c.getPosition() == 27) return false;

            if(player == 0 && c.getPosition() < start) return false;

            if(player == 1 && ((c.getPosition() > 12 && c.getPosition() < 25) || c.getPosition() < start)) return false;
        }

        return true;
    }

    private int getDestination(int start, int roll, int player) {
        if(start == 0) {
            return 13 - roll;
        } else if(start == 27) {
            return 25 - roll;
        }

        if(player == 0) {
            int dest = start < 13 ? start - roll : start + roll;

            if(dest < 1) dest = 13 - dest;

            // trying to take piece off board
            if(dest > 24) {
                if(canBearOff(player,19) && dest == 25) return 25;
                if(!canBearOff(player,start)) return -1;
                return 25;
            }

            return dest;
        }

        int dest = start < 13 ? start + roll : start - roll;

        if(start > 12 && dest <= 12) dest = 13 - dest;

        if(start < 13 && dest > 12) {
            if(canBearOff(player,7) && dest == 13) return 26;
            if(!canBearOff(player,start)) return -1;
            return 26;
        }

        return dest;
    }

    private boolean canMove(int start, int roll, int player) {
        if(start < 0 || start == 25 || start == 26 || start > 27) return false;

        Checker src = checkers.get(start);

        if(src.getCount() == 0 || src.getColor() != player) return false;

        if(player == 0) {
            if(start != 0 && checkers.get(0).getCount() > 0) return false;
        } else {
            if(start != 27 && checkers.get(27).getCount() > 0) return false;
        }

        int dest = getDestination(start,roll,player);

        if(dest < 0 || dest > 26) return false;

        return !isBlocked(dest,player);
    }

    public int getWinner() {
        int white = checkers.get(25).getCount();
        int black = checkers.get(26).getCount();

        if(white == 15) return -1;
        if(black == 15) return 1;

        return 0;
    }

    // called once between rolls
    private void updateLegalMoves() {
        legalMoves.clear();

        if(!rolled) return;

        // get remaining dice
        List<Integer> remaining = getRemaining();

        // loop through all positions and check if destination is legal
        // precalculates all legal starts and ends so that the player doesn't lag when selecting stuff
        for(int i = 0; i <= 27; ++i) {
            for(int roll : remaining) {
                if(!canMove(i,roll,currentPlayer)) continue;
                // calculate destination and either add it or create a new Set with it in the legalMoves
                int dest = getDestination(i,roll,currentPlayer);
                if(legalMoves.containsKey(i)) legalMoves.get(i).add(dest);
                else {
                    HashSet<Integer> end = new HashSet<Integer>();
                    end.add(dest);
                    legalMoves.put(i,end);
                }
            }
        }
    }

    // returns set of all keys in legal moves this turn
    public Set<Integer> getLegalMoveStarts() {
        return legalMoves.keySet();
    }

    // returns set of all destinations for selected start in legal moves this turn
    public Set<Integer> getLegalMoveEnds() {
        if(selected == -1 || !rolled) return new HashSet<Integer>();

        return legalMoves.get(selected);
    }

    public boolean makeMove(int start, int end) {
        if(!getLegalMoveEnds().contains(end)) return false;

        int usedRoll = -1;
        int usedRollIndex = -1;
        int player = checkers.get(start).getColor();

        for(int i = 0; i < remainingDice.size(); ++i) {
            if(availableDice.get(i) == false) continue;
            int roll = remainingDice.get(i);
            if(getDestination(start,roll, checkers.get(start).getColor()) == end) {
                usedRoll = roll;
                usedRollIndex = i;
                break;
            }
        }

        if(usedRoll == -1) return false;

        boolean killed = checkers.get(end).getCount() > 0 && checkers.get(end).getColor() != player;

        BackgammonMove move = new BackgammonMove(start,end,usedRoll);
        move.setUndoData(usedRollIndex, killed);
        moveHistory.add(move);
        move.play(this);

        updateLegalMoves();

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

        availableDice.set(move.getRollIndex(),false);
        selected = -1;
    }

    public void undoLastMove() {
        if(moveHistory.isEmpty()) return;

        BackgammonMove move = (BackgammonMove) moveHistory.get(moveHistory.size()-1);

        Checker src = checkers.get(move.getSrc());
        Checker dest = checkers.get(move.getDest());
        int player = src.getColor();
        int opp = player == 0 ? 1 : 0;

        if(move.getKilled()) {
            dest.setColor(opp);
            dest.setCount(1);
            if(opp == 0) {
                checkers.get(0).setCount(checkers.get(0).getCount()-1);
            } else {
                checkers.get(27).setCount(checkers.get(27).getCount()-1);
            }
        } else {
            dest.setCount(dest.getCount()-1);
        }

        src.setCount(src.getCount()+1);

        availableDice.set(move.getRollIndex(),true);
        moveHistory.remove(moveHistory.size()-1);
        updateLegalMoves();
    }

    public boolean canEndTurn(int player) {
        return rolled && getLegalMoveStarts().isEmpty() && getLegalMoveEnds().isEmpty();
    }

    public boolean canUndo(int player) {
        if(moveHistory.isEmpty()) return false;
        BackgammonMove move = (BackgammonMove) moveHistory.get(moveHistory.size()-1);
        if(checkers.get(move.getSrc()).getColor() != player) return false;
        return true;
    }

    // resets the checkers to their starting state
    public void reset() {
        checkers.clear();
        remainingDice.clear();
        moveHistory.clear();

        for(int i = 0; i <= 27; ++i) {
            checkers.add(new Checker(i));
        }

        // hard coded start positions for all of the checkers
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
    }

    public List<Checker> getCheckers() {
        return checkers;
    }
}
