import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.Random;
import javax.swing.*;

// Player class
class Player {
    int x, y, width = 80, height = 10;

    public Player(int x, int y) {
        this.x = x;
        this.y = y;
    }

    public void move(int dx) {
        x += dx;
        if (x < 0) x = 0;
        if (x > 400 - width) x = 400 - width;
    }

    public void draw(Graphics g) {
        g.setColor(Color.CYAN);
        g.fillRect(x, y, width, height);
        g.setColor(Color.WHITE);
        g.drawRect(x - 2, y - 2, width + 4, height + 4); // glow effect
    }
}

// Ball class
class Ball {
    int x, y, size = 20, speed;
    Color color;
    Random rand = new Random();

    public Ball() {
        reset();
    }

    public void update() {
        y += speed;
    }

    public void reset() {
        x = rand.nextInt(380);
        y = 0;
        speed = 2 + rand.nextInt(3); // speed 2-4
        color = new Color(rand.nextInt(256), rand.nextInt(256), rand.nextInt(256));
    }

    public void draw(Graphics g) {
        g.setColor(color);
        g.fillOval(x, y, size, size);
    }
}

// Main Game Panel
class GamePanel extends JPanel implements ActionListener, KeyListener {
    Player player = new Player(160, 350);
    ArrayList<Ball> balls = new ArrayList<>();
    Timer timer = new Timer(20, this);
    int score = 0, missed = 0;
    boolean gameOver = false;

    public GamePanel() {
        for (int i = 0; i < 3; i++) balls.add(new Ball()); // start with 3 balls
        addKeyListener(this);
        setFocusable(true);
        timer.start();
    }

    @Override
    public void paint(Graphics g) {
        super.paint(g);

        // Background gradient
        Graphics2D g2 = (Graphics2D) g;
        GradientPaint gp = new GradientPaint(0, 0, Color.BLACK, 0, getHeight(), Color.DARK_GRAY);
        g2.setPaint(gp);
        g2.fillRect(0, 0, getWidth(), getHeight());

        // Draw player
        player.draw(g);

        // Draw balls
        for (Ball ball : balls) ball.draw(g);

        // Draw score and lives
        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.BOLD, 16));
        g.drawString("Score: " + score, 10, 20);
        g.drawString("Missed: " + missed + "/3", 300, 20);

        // Game Over
        if (gameOver) {
            g.setColor(Color.RED);
            g.setFont(new Font("Arial", Font.BOLD, 36));
            g.drawString("GAME OVER", 80, 200);
            timer.stop();
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (!gameOver) {
            for (Ball ball : balls) {
                ball.update();
                // Catch collision
                if (ball.y + ball.size >= player.y &&
                    ball.x + ball.size >= player.x &&
                    ball.x <= player.x + player.width) {
                    score++;
                    ball.reset();
                }
                // Missed ball
                if (ball.y > getHeight()) {
                    missed++;
                    ball.reset();
                    if (missed >= 3) gameOver = true;
                }
            }
            repaint();
        }
    }

    @Override
    public void keyPressed(KeyEvent e) {
        if (e.getKeyCode() == KeyEvent.VK_LEFT) player.move(-20);
        if (e.getKeyCode() == KeyEvent.VK_RIGHT) player.move(20);
    }

    @Override public void keyReleased(KeyEvent e) {}
    @Override public void keyTyped(KeyEvent e) {}
}

// Main class
public class CatchTheBallArcade {
    public static void main(String[] args) {
        JFrame frame = new JFrame("Catch the Ball - Arcade Edition");
        GamePanel panel = new GamePanel();
        frame.add(panel);
        frame.setSize(400, 400);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setVisible(true);
    }
}
