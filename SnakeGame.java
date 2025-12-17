//package snake_game;





import javax.swing.*;

import java.awt.*;

import java.awt.event.*;

import java.util.ArrayDeque;

import java.util.Deque;

import java.util.Random;



public class SnakeGame extends JFrame {

    public SnakeGame() {

        setTitle("Snake Game – Java Swing");

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        setResizable(false);



        GamePanel panel = new GamePanel();

        add(panel);

        pack();

        setLocationRelativeTo(null);

        setVisible(true);

    }



    public static void main(String[] args) {

        SwingUtilities.invokeLater(SnakeGame::new);

    }

}



class GamePanel extends JPanel implements ActionListener {

    // Grid and rendering constants

    private static final int TILE_SIZE = 25;

    private static final int COLS = 24;           // width in tiles

    private static final int ROWS = 20;           // height in tiles

    private static final int WIDTH = COLS * TILE_SIZE;

    private static final int HEIGHT = ROWS * TILE_SIZE;



    // Game timing (lower is faster)

    private static final int INITIAL_DELAY_MS = 120;



    // Snake data structures

    private Deque<Point> snake; // head at the front

    private Direction direction = Direction.RIGHT;

    private boolean canTurn = true; // prevent double turns within one tick

    private Point food;

    private final Random rng = new Random();



    // Game state

    private boolean running = false;

    private boolean gameOver = false;

    private int score = 0;

    private int highScore = 0;



    // Timer for the game loop

    private Timer timer;



    public GamePanel() {

        setPreferredSize(new Dimension(WIDTH, HEIGHT));

        setBackground(new Color(25, 25, 25));

        setFocusable(true);

        setupKeyBindings();

        startGame();

    }



    private void setupKeyBindings() {

        InputMap im = getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);

        ActionMap am = getActionMap();



        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_UP, 0), "UP");

        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_DOWN, 0), "DOWN");

        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_LEFT, 0), "LEFT");

        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_RIGHT, 0), "RIGHT");

        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_R, 0), "RESTART");

        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_Q, 0), "QUIT");



        am.put("UP", new AbstractAction() {

            @Override public void actionPerformed(ActionEvent e) {

                if (canTurn && direction != Direction.DOWN) {

                    direction = Direction.UP;

                    canTurn = false;

                }

            }

        });

        am.put("DOWN", new AbstractAction() {

            @Override public void actionPerformed(ActionEvent e) {

                if (canTurn && direction != Direction.UP) {

                    direction = Direction.DOWN;

                    canTurn = false;

                }

            }

        });

        am.put("LEFT", new AbstractAction() {

            @Override public void actionPerformed(ActionEvent e) {

                if (canTurn && direction != Direction.RIGHT) {

                    direction = Direction.LEFT;

                    canTurn = false;

                }

            }

        });

        am.put("RIGHT", new AbstractAction() {

            @Override public void actionPerformed(ActionEvent e) {

                if (canTurn && direction != Direction.LEFT) {

                    direction = Direction.RIGHT;

                    canTurn = false;

                }

            }

        });

        am.put("RESTART", new AbstractAction() {

            @Override public void actionPerformed(ActionEvent e) {

                if (gameOver) startGame();

            }

        });

        am.put("QUIT", new AbstractAction() {

            @Override public void actionPerformed(ActionEvent e) {

                System.exit(0);

            }

        });

    }



    private void startGame() {

        snake = new ArrayDeque<>();

        // Initialize snake centered

        int startX = COLS / 2;

        int startY = ROWS / 2;

        snake.addFirst(new Point(startX, startY));

        snake.addLast(new Point(startX - 1, startY));

        snake.addLast(new Point(startX - 2, startY));

        direction = Direction.RIGHT;

        canTurn = true;



        score = 0;

        gameOver = false;

        running = true;



        placeFood();



        if (timer != null) {

            timer.stop();

        }

        timer = new Timer(INITIAL_DELAY_MS, this);

        timer.start();

    }



    private void placeFood() {

        while (true) {

            int x = rng.nextInt(COLS);

            int y = rng.nextInt(ROWS);

            Point p = new Point(x, y);

            if (!snake.contains(p)) {

                food = p;

                break;

            }

        }

    }



    @Override

    public void actionPerformed(ActionEvent e) {

        if (running) {

            tick();

        }

    }



    private void tick() {

        // Move snake

        Point head = snake.peekFirst();

        Point next = new Point(head);



        switch (direction) {

            case UP    -> next.y -= 1;

            case DOWN  -> next.y += 1;

            case LEFT  -> next.x -= 1;

            case RIGHT -> next.x += 1;

        }



        // Wall collision -> game over (no wrap)

        if (next.x < 0 || next.x >= COLS || next.y < 0 || next.y >= ROWS) {

            endGame();

            return;

        }



        // Self-collision: allow moving into tail if it's about to move (common rule)

        Point tail = snake.peekLast();

        boolean movingIntoTail = next.equals(tail);



        if (!movingIntoTail && snake.contains(next)) {

            endGame();

            return;

        }



        // Add new head

        snake.addFirst(next);



        // Eat food?

        if (next.equals(food)) {

            score += 10;

            if (score > highScore) highScore = score;

            placeFood();

            // do not remove tail -> grow

        } else {

            // move forward -> remove tail

            snake.removeLast();

        }



        canTurn = true;

        repaint();

    }



    private void endGame() {

        running = false;

        gameOver = true;

        timer.stop();

        repaint();

    }



    @Override

    protected void paintComponent(Graphics g) {

        super.paintComponent(g);



        Graphics2D g2 = (Graphics2D) g;

        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);



        // Draw grid background (optional subtle grid)

        g2.setColor(new Color(34, 34, 34));

        for (int x = 0; x <= COLS; x++) {

            g2.drawLine(x * TILE_SIZE, 0, x * TILE_SIZE, HEIGHT);

        }

        for (int y = 0; y <= ROWS; y++) {

            g2.drawLine(0, y * TILE_SIZE, WIDTH, y * TILE_SIZE);

        }



        // Draw food

        if (food != null) {

            int fx = food.x * TILE_SIZE;

            int fy = food.y * TILE_SIZE;

            g2.setColor(new Color(220, 70, 70));

            g2.fillRoundRect(fx + 4, fy + 4, TILE_SIZE - 8, TILE_SIZE - 8, 8, 8);

        }



        // Draw snake

        int i = 0;

        for (Point p : snake) {

            int sx = p.x * TILE_SIZE;

            int sy = p.y * TILE_SIZE;

            if (i == 0) {

                // head

                g2.setColor(new Color(80, 200, 120));

                g2.fillRoundRect(sx + 2, sy + 2, TILE_SIZE - 4, TILE_SIZE - 4, 8, 8);

                // eyes

                g2.setColor(Color.BLACK);

                if (direction == Direction.LEFT || direction == Direction.RIGHT) {

                    int ex = direction == Direction.RIGHT ? sx + TILE_SIZE - 10 : sx + 6;

                    g2.fillOval(ex, sy + 6, 6, 6);

                    g2.fillOval(ex, sy + TILE_SIZE - 12, 6, 6);

                } else {

                    int ey = direction == Direction.DOWN ? sy + TILE_SIZE - 10 : sy + 6;

                    g2.fillOval(sx + 6, ey, 6, 6);

                    g2.fillOval(sx + TILE_SIZE - 12, ey, 6, 6);

                }

            } else {

                // body segments with gradient shade

                g2.setColor(new Color(60, 170, 100));

                g2.fillRoundRect(sx + 3, sy + 3, TILE_SIZE - 6, TILE_SIZE - 6, 8, 8);

            }

            i++;

        }



        // HUD

        g2.setColor(Color.WHITE);

        g2.setFont(new Font("Consolas", Font.PLAIN, 16));

        String hud = String.format("Score: %d   High: %d", score, highScore);

        g2.drawString(hud, 12, 20);



        if (gameOver) {

            drawGameOver(g2);

        }

    }



    private void drawGameOver(Graphics2D g2) {

        String over = "GAME OVER";

        String hint = "Press R to Restart • Q to Quit";



        g2.setColor(new Color(0, 0, 0, 170));

        g2.fillRect(0, 0, WIDTH, HEIGHT);



        g2.setColor(Color.WHITE);

        g2.setFont(new Font("Consolas", Font.BOLD, 36));

        FontMetrics fm = g2.getFontMetrics();

        int ox = (WIDTH - fm.stringWidth(over)) / 2;

        int oy = HEIGHT / 2 - 20;

        g2.drawString(over, ox, oy);



        g2.setFont(new Font("Consolas", Font.PLAIN, 18));

        FontMetrics fm2 = g2.getFontMetrics();

        int hx = (WIDTH - fm2.stringWidth(hint)) / 2;

        g2.drawString(hint, hx, oy + 40);

    }



    private enum Direction { UP, DOWN, LEFT, RIGHT }

}

