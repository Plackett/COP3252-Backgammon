import java.awt.Graphics;
import java.awt.Point;
import java.util.List;
import java.util.ArrayList;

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

    // resets the checkers to their starting state
    public void reset() {
        checkers = new ArrayList<Checker>();

        for(int i = 0; i < 27; ++i) {
            checkers.add(new Checker(i));
        }

        addCheckers(
            0,1,5,
            1,5,3,
            1,7,4,
            0,12,2,
            1,13,5,
            0,17,3,
            0,19,4,
            1,24,2
        );
    }
    

    public BackgammonGameData() {
        reset();
    }

    public BackgammonGameData(List<Checker> data) {
        checkers = data;
    } 

    public List<Checker> getCheckers() {
        return checkers;
    }
}
