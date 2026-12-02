import javax.swing.JPanel;
import javax.swing.JLayeredPane;
import java.awt.Graphics;
import java.util.List;
import java.util.ArrayList;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.JButton;
import javax.swing.JLabel;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.util.Timer;
import java.util.TimerTask;
import java.awt.Point;
import java.util.Date;
import java.awt.Font;
import java.awt.Color;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;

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
    private JPanel display;

    private JPanel boardPanel;
    private JButton[] buttons = new JButton[4];
    private JLabel message;
    private JPanel controls;
    private int botSpeed = 100;

    private class resizeHandler extends ComponentAdapter {
        public void componentResized(ComponentEvent e) {
            Font textFont = new Font(Font.MONOSPACED,Font.PLAIN,getWidth()/25);

            for(int i = 0; i < buttons.length; ++i) {
                buttons[i].setFont(textFont);
            }
        }
    }

    public Game(JPanel disp, Board b, Pieces p, GameData d, BoardUtility g, Player one, Player two) {
        board = b;
        data = d;
        pieces = p;
        geom = g;
        players[0] = one;
        players[1] = two;
	display = disp;

        JPanel modal = new JPanel();

        modal. setLayout(new BorderLayout());

        boardPanel = new JPanel() {
            public void paintComponent(Graphics g) {
                geom.update(getWidth(),getHeight());
                board.update(g,geom,this);
                pieces.update(g,data,geom,this);
            }
        };

        boardPanel.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                if(players[current].handleClick(data, geom, e.getPoint())) action(PlayerAction.END);
                refresh();
            }
        });	

        controls = new JPanel();
        controls.setLayout(new GridLayout(1,3));

        buttons[0] = new JButton("Roll Dice");
        buttons[1] = new JButton("Undo Move");
        buttons[2] = new JButton("End Turn");

        buttons[0].addActionListener(e -> action(PlayerAction.ROLL));
        buttons[1].addActionListener(e -> action(PlayerAction.UNDO));
        buttons[2].addActionListener(e -> action(PlayerAction.END));

        message = new JLabel("Player 1's Turn");
	buttons[3] = new JButton("Menu");
	buttons[3].addActionListener(e -> { reset(); display.setVisible(true); setVisible(false); });

        Color buttonBack = new Color(0.0f,0.0f,0.0f,0.1f);
        Color panelBack = new Color(0.0f,0.0f,0.0f,0.0f);

        buttons[0].setBackground(buttonBack);
        buttons[1].setBackground(buttonBack);
        buttons[2].setBackground(buttonBack);
        buttons[3].setBackground(buttonBack);

        controls.setBackground(panelBack);

        controls.add(buttons[0]);
        controls.add(buttons[1]);
        controls.add(buttons[2]);

        add(boardPanel, JLayeredPane.DEFAULT_LAYER);
        modal.add(controls, BorderLayout.SOUTH);
        modal.add(message, BorderLayout.NORTH);
	modal.add(buttons[3], BorderLayout.NORTH);
        add(modal, JLayeredPane.MODAL_LAYER);

    resizeHandler rh = new resizeHandler();

    addComponentListener(rh);
    
	Timer t = new Timer();

	t.scheduleAtFixedRate(new TimerTask() {
		public void run() {
			if(players[current].handleClick(data, geom, new Point(0,0))) action(PlayerAction.END);
                	refresh();
		}
	}, new Date(), botSpeed);
    }

    private void action(PlayerAction action) {
        boolean next = players[current].handleAction(data,action);

        if(next) {
            current = (current + 1) % players.length;
            data.setPlayer(current);
            message.setText("Player " + (current + 1) + "\'s Turn");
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
        BackgammonGameData specifics = (BackgammonGameData) data;
        buttons[0].setEnabled(!specifics.hasRolled());
        buttons[1].setEnabled(specifics.canUndo(current));
        buttons[2].setEnabled(specifics.canEndTurn(current));
        boardPanel.repaint();
        revalidate();
    }

    public int getCurrentPlayer() {
        return current;
    }
}
