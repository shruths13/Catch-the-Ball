import java.awt.event.*;
import java.util.Random;
import javax.swing.*;

public class RPSGameGUI {
    public static void main(String[] args) {
        JFrame frame = new JFrame("Rock Paper Scissors");
        frame.setSize(400, 300);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout(null);

        JLabel label = new JLabel("Choose Rock, Paper, or Scissors:");
        label.setBounds(100, 20, 250, 30);
        frame.add(label);

        String[] options = {"Rock", "Paper", "Scissors"};
        Random rand = new Random();

        JButton rockBtn = new JButton("Rock");
        rockBtn.setBounds(50, 80, 100, 40);
        JButton paperBtn = new JButton("Paper");
        paperBtn.setBounds(150, 80, 100, 40);
        JButton scissorsBtn = new JButton("Scissors");
        scissorsBtn.setBounds(250, 80, 100, 40);

        JLabel resultLabel = new JLabel("");
        resultLabel.setBounds(100, 150, 250, 30);

        frame.add(rockBtn);
        frame.add(paperBtn);
        frame.add(scissorsBtn);
        frame.add(resultLabel);

        ActionListener listener = e -> {
            String playerChoice = ((JButton) e.getSource()).getText();
            String computerChoice = options[rand.nextInt(3)];

            if (playerChoice.equals(computerChoice)) {
                resultLabel.setText("Tie! Computer chose " + computerChoice);
            } else if ((playerChoice.equals("Rock") && computerChoice.equals("Scissors")) ||
                       (playerChoice.equals("Paper") && computerChoice.equals("Rock")) ||
                       (playerChoice.equals("Scissors") && computerChoice.equals("Paper"))) {
                resultLabel.setText("You Win! Computer chose " + computerChoice);
            } else {
                resultLabel.setText("You Lose! Computer chose " + computerChoice);
            }
        };

        rockBtn.addActionListener(listener);
        paperBtn.addActionListener(listener);
        scissorsBtn.addActionListener(listener);

        frame.setVisible(true);
    }
}
