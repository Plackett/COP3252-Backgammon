import javax.swing.JPanel;
import javax.swing.JLayeredPane;
import java.awt.Graphics;
import java.util.List;
import java.util.ArrayList;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.JButton;
import javax.swing.JLabel;
import java.awt.GridLayout;
import javax.swing.Timer;
import java.awt.Point;
import java.util.Date;
import java.awt.Font;
import java.awt.Color;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import javax.swing.border.LineBorder;

/**
 *  This class holds a board and pieces and gameData and manages a game
 */
public class Game extends JLayeredPane {
    private Board board; // helper functions that draw static game elements
    private BoardUtility geom; // math for calculating board geometry and moves
    private Pieces pieces; // helper functions that draw dynamic game elements
    private GameData data; // serializable data that contains everything you need to get the current state of the game
    private Player[] players = new Player[2]; // generic interfaces that can be HumanPlayers, CPUPlayers, or NetworkPlayers
    int current = 0; // current Player
    private JPanel display; // reference to original Menu so you can go back
    private Menu m; // actual reference to JFrame that holds everything

    private JPanel boardPanel; // JPanel that holds the game itself
    private JButton[] buttons = new JButton[4]; // Roll Dice, Undo Move, End Turn, Menu
    private JLabel message; // Turn indicator in top left
    private JPanel controls; // JPanel for bottom that holds the first three buttons
    private JPanel header; // JPanel for menu button and current player indicator
    private int botSpeed = 100; // bot turn speed in milliseconds

    // helper function for making JButtons
    private JButton newJButton(String text) {
        JButton button = new JButton(text);

        // transparent sort of background
        button.setForeground(Color.WHITE);
        button.setBackground(new Color(1.0f,1.0f,1.0f,0.5f));
        button.setOpaque(false);
        button.setContentAreaFilled(false);
        button.setFocusPainted(false);
        button.setBorder(new LineBorder(Color.WHITE));

        return button;
    }

    // automatically resizes font size when window size is changed
    private class resizeHandler extends ComponentAdapter {
        public void componentResized(ComponentEvent e) {
            int w = getWidth();
            int h = getHeight();

            Font textFont = new Font(Font.MONOSPACED,Font.PLAIN,w/25);

            for(int i = 0; i < buttons.length; ++i) {
                buttons[i].setFont(textFont);
            }

            message.setFont(textFont);

            // set heights for button panels and thingamabobs
            int headerHeight = h/15;
            int controlsHeight = h/12;

            boardPanel.setBounds(0,0,w,h);
            header.setBounds(0,0,w,headerHeight);
            controls.setBounds(0,h-controlsHeight,w,controlsHeight);
        }
    }

    // generic two player Game panel
    public Game(Menu menu, JPanel disp, Board b, Pieces p, GameData d, BoardUtility g, Player one, Player two) {
        board = b;
        data = d;
        pieces = p;
        geom = g;
        players[0] = one;
        players[1] = two;
        display = disp;
        m = menu;

        setLayout(null);

        // calls all of the update functions for the game components
        boardPanel = new JPanel() {
            public void paintComponent(Graphics g) {
                geom.update(getWidth(),getHeight());
                board.update(g,geom,this);
                pieces.update(g,data,geom,this);
            }
        };

        // sends handleClick event to Players with mouse position to calculate what checker to select
        boardPanel.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                // so that bots can send end turn events
                if(players[current].handleClick(data, geom, e.getPoint())) action(PlayerAction.END);
                refresh();
            }
        });

        add(boardPanel, JLayeredPane.DEFAULT_LAYER);

        // bottom of the screen control panel
        controls = new JPanel();
        controls.setLayout(new GridLayout(1,3));

        buttons[0] = newJButton("Roll Dice");
        buttons[1] = newJButton("Undo Move");
        buttons[2] = newJButton("End Turn");

        buttons[0].addActionListener(e -> action(PlayerAction.ROLL));
        buttons[1].addActionListener(e -> action(PlayerAction.UNDO));
        buttons[2].addActionListener(e -> action(PlayerAction.END));

        // player turn indicator
        message = new JLabel("Player 1's Turn");
        message.setForeground(Color.WHITE);

        buttons[3] = newJButton("Menu");
        buttons[3].addActionListener(e -> { m.setContentPane(display); });

        controls.add(buttons[0]);
        controls.add(buttons[1]);
        controls.add(buttons[2]);

        add(controls, JLayeredPane.MODAL_LAYER);

        header = new JPanel();
        header.setLayout(new GridLayout(1,2));
        header.add(message);
        header.add(buttons[3]);
        add(header, JLayeredPane.MODAL_LAYER);

        // make the background invisible
        header.setOpaque(false);
        controls.setOpaque(false);

        resizeHandler rh = new resizeHandler();

        addComponentListener(rh);

        // bot timer for each move it takes
        Timer t = new Timer(botSpeed, e -> {
            if(players[current].handleClick(data, geom, new Point(0,0))) action(PlayerAction.END);
            refresh();

        });

        t.setCoalesce(true);
        t.start();

    }

    private void action(PlayerAction action) {
        boolean next = players[current].handleAction(data,action);

        if(next) {
            current = (current + 1) % players.length;
            data.setPlayer(current);
            message.setText("Player " + (current + 1) + "\'s Turn");
            if(data.getWinner() == -1) {
                message.setText("Player 1 Wins!!!");
            } else if(data.getWinner() == 1) {
                message.setText("Player 2 Wins!!!");
            }
        }

        refresh();
    }

    public void reset() {
        data.reset();
        current = 0;
        message.setText("Player 1's turn");
        refresh();
    }

    public void refresh() {
        revalidate();
        BackgammonGameData specifics = (BackgammonGameData) data;
        buttons[0].setEnabled(!specifics.hasRolled());
        buttons[1].setEnabled(specifics.canUndo(current));
        buttons[2].setEnabled(specifics.canEndTurn(current));
        boardPanel.repaint();
    }

    public int getCurrentPlayer() {
        return current;
    }
}
