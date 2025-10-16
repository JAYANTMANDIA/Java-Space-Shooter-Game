package mininggame;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

public class MiniMines extends JPanel implements ActionListener, KeyListener {

    private Timer timer;
    private int score = 0;
    private int lives = 3;
    private int level = 1;

    private int playerX = 275, playerY = 600, playerWidth = 50, playerHeight = 50;
    private boolean leftPressed = false;
    private boolean rightPressed = false;
    private boolean shooting = false;
    private int shootCooldown = 0;

    private List<int[]> bullets = new ArrayList<>(); // {x, y}
    private List<int[]> enemies = new ArrayList<>(); // {x, y}
    private List<int[]> explosions = new ArrayList<>(); // {x, y, timer}
    private List<int[]> stars = new ArrayList<>();

    private int enemySpeed = 2;
    private Random rand = new Random();
    private boolean gameOver = false;

    public MiniMines() {
        JFrame frame = new JFrame("Space Shooter Enhanced");
        frame.setSize(600, 700);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.add(this);
        frame.setVisible(true);
        frame.addKeyListener(this);

        // Initialize stars
        for (int i = 0; i < 50; i++) {
            stars.add(new int[]{rand.nextInt(600), rand.nextInt(700)});
        }

        timer = new Timer(20, this);
        timer.start();
    }

    @Override
    public void paintComponent(Graphics g) {
        super.paintComponent(g);
        // Background
        g.setColor(Color.BLACK);
        g.fillRect(0, 0, 600, 700);

        // Draw stars
        g.setColor(Color.WHITE);
        for (int[] s : stars) {
            g.fillOval(s[0], s[1], 2, 2);
        }

        // Draw player spaceship (triangle shape)
        drawPlayer(g, playerX, playerY, playerWidth, playerHeight);

        // Draw bullets
        g.setColor(Color.YELLOW);
        for (int[] b : bullets) {
            g.fillRect(b[0], b[1], 5, 15);
        }

        // Draw enemies (red rectangles)
        g.setColor(Color.RED);
        for (int[] e : enemies) {
            g.fillRect(e[0], e[1], 50, 50);
        }

        // Draw explosions
        g.setColor(Color.ORANGE);
        for (int[] exp : explosions) {
            g.fillOval(exp[0], exp[1], 30, 30);
        }

        // Score, lives, level
        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.BOLD, 25));
        g.drawString("Score: " + score, 10, 30);
        g.drawString("Lives: " + lives, 450, 30);
        g.drawString("Level: " + level, 250, 30);

        // Game Over
        if (gameOver) {
            g.setColor(Color.YELLOW);
            g.setFont(new Font("Arial", Font.BOLD, 50));
            g.drawString("GAME OVER", 120, 350);
            g.setFont(new Font("Arial", Font.BOLD, 25));
            g.drawString("Press R to Restart", 160, 400);
        }
    }

    private void drawPlayer(Graphics g, int x, int y, int w, int h) {
        g.setColor(Color.CYAN);
        int[] px = {x, x + w / 2, x + w};
        int[] py = {y + h, y, y + h};
        g.fillPolygon(px, py, 3);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (!gameOver) {
            // Move stars (background)
            for (int[] s : stars) {
                s[1] += 2;
                if (s[1] > 700) s[1] = 0;
            }

            // Move player
            if (leftPressed && playerX > 0) playerX -= 8;
            if (rightPressed && playerX + playerWidth < 600) playerX += 8;

            // Shoot bullets
            if (shooting && shootCooldown <= 0) {
                bullets.add(new int[]{playerX + playerWidth / 2 - 2, playerY});
                shootCooldown = 10;
            }
            if (shootCooldown > 0) shootCooldown--;

            // Move bullets
            Iterator<int[]> itb = bullets.iterator();
            while (itb.hasNext()) {
                int[] b = itb.next();
                b[1] -= 10;
                if (b[1] < 0) itb.remove();
            }

            // Move enemies
            Iterator<int[]> ite = enemies.iterator();
            while (ite.hasNext()) {
                int[] en = ite.next();
                en[1] += enemySpeed;
                Rectangle playerRect = new Rectangle(playerX, playerY, playerWidth, playerHeight);
                Rectangle enemyRect = new Rectangle(en[0], en[1], 50, 50);
                if (playerRect.intersects(enemyRect)) {
                    lives--;
                    explosions.add(new int[]{playerX, playerY, 10});
                    ite.remove();
                    if (lives <= 0) gameOver = true;
                }
                if (en[1] > 700) ite.remove();
            }

            // Bullet collision with enemies
            for (Iterator<int[]> bulletIt = bullets.iterator(); bulletIt.hasNext(); ) {
                int[] b = bulletIt.next();
                for (Iterator<int[]> enemyIt = enemies.iterator(); enemyIt.hasNext(); ) {
                    int[] en = enemyIt.next();
                    Rectangle bulletRect = new Rectangle(b[0], b[1], 5, 15);
                    Rectangle enemyRect = new Rectangle(en[0], en[1], 50, 50);
                    if (bulletRect.intersects(enemyRect)) {
                        bulletIt.remove();
                        enemyIt.remove();
                        score += 10;
                        explosions.add(new int[]{en[0], en[1], 10});
                        // Increase difficulty
                        if (score % 50 == 0) {
                            level++;
                            enemySpeed++;
                        }
                        break;
                    }
                }
            }

            // Update explosions
            Iterator<int[]> expIt = explosions.iterator();
            while (expIt.hasNext()) {
                int[] ex = expIt.next();
                ex[2]--;
                if (ex[2] <= 0) expIt.remove();
            }

            // Spawn enemies more frequently at higher levels
            if (rand.nextInt(40 - level * 2) == 0) {
                enemies.add(new int[]{rand.nextInt(550), -50});
            }

            repaint();
        }
    }

    @Override
    public void keyPressed(KeyEvent e) {
        int key = e.getKeyCode();
        if (key == KeyEvent.VK_LEFT) leftPressed = true;
        if (key == KeyEvent.VK_RIGHT) rightPressed = true;
        if (key == KeyEvent.VK_SPACE) shooting = true;
        if (key == KeyEvent.VK_R && gameOver) restartGame();
    }

    @Override
    public void keyReleased(KeyEvent e) {
        int key = e.getKeyCode();
        if (key == KeyEvent.VK_LEFT) leftPressed = false;
        if (key == KeyEvent.VK_RIGHT) rightPressed = false;
        if (key == KeyEvent.VK_SPACE) shooting = false;
    }

    @Override
    public void keyTyped(KeyEvent e) {}

    private void restartGame() {
        enemies.clear();
        bullets.clear();
        explosions.clear();
        playerX = 275;
        score = 0;
        lives = 3;
        level = 1;
        enemySpeed = 2;
        gameOver = false;
        repaint();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(MiniMines::new);
    }
}
