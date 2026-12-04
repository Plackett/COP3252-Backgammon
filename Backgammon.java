import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JButton;
import javax.swing.JRadioButton;
import javax.swing.ButtonGroup;
import javax.swing.JLabel;
import javax.swing.JTextField;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BoxLayout;
import java.awt.Font;

class Menu extends JFrame {
    private JPanel display;
    private JLabel title;
    private JButton play;
    private ButtonGroup network;
    private JRadioButton local, net;
    private String[] playerOptions = { "Human", "CPU" };
    private List<JComboBox> players = new ArrayList<JComboBox>();
    private JTextField ip;
    private JTextField port;
    private Game game;
    private Font titleFont, textFont;

    private Player getPlayer(int index) {
        if(players.get(index).getSelectedIndex() == 0) {
            return new HumanPlayer(index);
        } else {
            return new CPUPlayer(index);
        }
    }

    private class playListener implements ActionListener {
        public void actionPerformed(ActionEvent e) {
            Player one = getPlayer(0);
            Player two = getPlayer(1);

            game = new Game(Menu.this,display, new BackgammonBoard(),new BackgammonPieces(),new BackgammonGameData(), new BackgammonUtility(), one, two);

            setContentPane(game);
        }
    }

    public void fixFonts() {
        titleFont = new Font(Font.SERIF, Font.BOLD, getHeight()/10);
        textFont = new Font(Font.SANS_SERIF, Font.PLAIN, getHeight()/12);
        title.setFont(titleFont);
        local.setFont(textFont);
        net.setFont(textFont);
        players.get(0).setFont(textFont);
        players.get(1).setFont(textFont);
        play.setFont(textFont);
        super.doLayout();
    }

    public Menu() {
        setDefaultCloseOperation( JFrame.EXIT_ON_CLOSE );

        setTitle("Backgammon!");

        display = new JPanel();

        BoxLayout box = new BoxLayout(display,BoxLayout.Y_AXIS);

        display.setLayout(box);

        titleFont = new Font(Font.SERIF, Font.BOLD, 50);
        textFont = new Font(Font.SANS_SERIF, Font.PLAIN, 24);

        title = new JLabel("<html><b>Backgammon!</b><html>");
        title.setFont(titleFont);

        display.add(title);

        network = new ButtonGroup();
        local = new JRadioButton("Local");
        local.setActionCommand("Local");
        net = new JRadioButton("Network");
        network.add(local);
        network.add(net);

        local.setFont(textFont);
        net.setFont(textFont);

        display.add(local);
        display.add(net);

        players.add(new JComboBox<String>(playerOptions));
        players.add(new JComboBox<String>(playerOptions));

        display.add(players.get(0));
        display.add(players.get(1));

        players.get(0).setFont(textFont);
        players.get(1).setFont(textFont);

        ActionListener networkListener = (ActionEvent e) -> {
            if(network.getSelection().getActionCommand() == "Local") {
                players.get(1).setVisible(true);
            } else {
                players.get(1).setVisible(false);
            }
        };

        local.addActionListener(networkListener);
        net.addActionListener(networkListener);


        play = new JButton("Play!");
        playListener pl = new playListener();
        play.addActionListener(pl);
        display.add(play);

        play.setFont(textFont);

        add(display);

        setSize(640,480);
        setVisible(true);

    }

    public void doLayout() {
        super.doLayout();
        fixFonts();
    }

}

public class Backgammon {
    public static void main(String[] args) {
        Menu m = new Menu();
    }
}

