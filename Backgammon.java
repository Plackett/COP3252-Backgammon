import javax.swing.JFrame;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JButton;
import javax.swing.JRadioButton;
import javax.swing.ButtonGroup;
import javax.swing.JLabel;
import javax.swing.JTextField;
import java.awt.event.*;

public class Backgammon {
    private JButton play;
    private JFrame main;
    private ButtonGroup network;
    private String[] playerOptions = { "Human", "CPU" };
    private JComboBox players[] = new JComboBox[2];
    private JTextField ip;
    private JTextField port;
    private Game game; 

    private Player getPlayer(int index) {
        if(players[index].getSelectedIndex() == 0) {
            return new HumanPlayer(index);
        } else {
            return new CPUPlayer(index);
        }
    }

    private class playListener implements ActionListener {
        public void actionPerformed(ActionEvent e) {
            Player one = getPlayer(0);
            Player two = getPlayer(1);

            game = new Game(new BackgammonBoard(),new BackgammonPieces(),new BackgammonGameData(), new BackgammonUtility(), one, two);

            main.add(game);
        }
    }

    public Backgammon() {
        main = new JFrame();
        main.setDefaultCloseOperation( JFrame.EXIT_ON_CLOSE );

        JLabel title = new JLabel("<p><strong>Backgammon!</strong><p>");

        main.add(title);

        network = new ButtonGroup();
        JRadioButton local = new JRadioButton("Local");
        local.setActionCommand("Local");
        JRadioButton net = new JRadioButton("Network");
        network.add(local);
        network.add(net);

        ActionListener networkListener = (ActionEvent e) -> {
            if(network.getSelection().getActionCommand() == "Local") {
                players[1].setVisible(true);
            } else {
                players[1].setVisible(false);
            }
        };

        local.addActionListener(networkListener);
        net.addActionListener(networkListener);

        main.add(local);
        main.add(net);

        players[0] = new JComboBox(playerOptions);
        players[1] = new JComboBox(playerOptions);

        main.add(players[0]);
        main.add(players[1]);

        play = new JButton("Play!");

        play.addActionListener(playListener);
        main.add(play);

        main.setSize(640,480);
        main.setVisible(true);

    }

    public static void main(String[] args) {
        Backgammon b = new Backgammon();
    }
}

