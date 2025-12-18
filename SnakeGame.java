import java.awt.*;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.ArrayDeque;
import java.util.Deque;

public class SnakeGame extends Canvas implements Runnable, KeyListener {
  public static int WINDOW_SIZE = 400;
  public static int GAME_SIZE = 20;
  public static int CELL_SIZE = WINDOW_SIZE / GAME_SIZE;
  public static int GAME_SPEED = 300;
  public static Deque<Point> snake = new ArrayDeque<>();
  public static Point movement = new Point(1, 0);
  public static Point food = new Point(-1, -1);
  public static Frame frame = new Frame("Snake Game");
  public boolean isAlive = true;

  public SnakeGame() {
    setSize(WINDOW_SIZE, WINDOW_SIZE);
    setBackground(Color.BLACK);
    addKeyListener(this);
    setFocusable(true);

    snake.addFirst(new Point(GAME_SIZE / 2, GAME_SIZE / 2));
    createFood();
  }

  @Override
  public void keyPressed(KeyEvent e) {
    int key = e.getKeyCode();

    if ((key == KeyEvent.VK_UP || key == KeyEvent.VK_W) && movement.y == 0) {
      movement.x = 0;
      movement.y = -1;
    }
    if ((key == KeyEvent.VK_DOWN || key == KeyEvent.VK_S) && movement.y == 0) {
      movement.x = 0;
      movement.y = 1;
    }
    if ((key == KeyEvent.VK_LEFT || key == KeyEvent.VK_A) && movement.x == 0) {
      movement.x = -1;
      movement.y = 0;
    }
    if ((key == KeyEvent.VK_RIGHT || key == KeyEvent.VK_D) && movement.x == 0) {
      movement.x = 1;
      movement.y = 0;
    }
  }

  @Override
  public void keyReleased(KeyEvent e) {
  }

  @Override
  public void keyTyped(KeyEvent e) {
  }

  public void moveSnake() {
    Point head = snake.getFirst();
    Point newHead = new Point(head.x + movement.x, head.y + movement.y);

    boolean isWallCollision = newHead.x < 0 || newHead.y < 0 || newHead.x == GAME_SIZE || newHead.y == GAME_SIZE;
    boolean isSelfCollision = snake.contains(newHead);

    if (isWallCollision || isSelfCollision) {
      isAlive = false;
      return;
    }

    snake.addFirst(newHead);
    boolean isFoodCollision = newHead.x == food.x && newHead.y == food.y;

    if (isFoodCollision) {
      createFood();
    } else {
      snake.removeLast();
    }
  }

  @Override
  public void paint(Graphics g) {
    g.setColor(new Color(255, 0, 0));
    g.fillRect(food.x * CELL_SIZE, food.y * CELL_SIZE, CELL_SIZE, CELL_SIZE);

    g.setColor(new Color(0, 255, 0));
    for (Point p : snake) {
      g.fillRect(p.x * CELL_SIZE, p.y * CELL_SIZE, CELL_SIZE, CELL_SIZE);
    }
  }

  @Override
  public void run() {
    while (isAlive) {
      moveSnake();
      repaint();

      try {
        Thread.sleep(GAME_SPEED);
      } catch (InterruptedException e) {
        e.printStackTrace();
      }
    }

    System.out.println("Game Over!");
  }

  public void createFood() {
    food.x = (int) (Math.random() * GAME_SIZE);
    food.y = (int) (Math.random() * GAME_SIZE);
  }

  public synchronized void start() {
    new Thread(this).run();
  }

  public static void main(String[] args) {
    SnakeGame game = new SnakeGame();

    frame.add(game);
    frame.pack();
    frame.setSize(WINDOW_SIZE, WINDOW_SIZE);
    frame.setResizable(false);
    frame.setVisible(true);
    frame.addWindowListener(new WindowAdapter() {
      public void windowClosing(WindowEvent e) {
        System.exit(0);
      }
    });

    game.start();
  }
}