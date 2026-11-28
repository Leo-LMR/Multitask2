package multitask2.view;

import com.github.forax.zen.ApplicationContext;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.util.Objects;


public final class MenuView {

  /** Couleur de fond de la fenêtre. */
  private static final Color BACKGROUND = new Color(24, 26, 32);
  private static final int BUTTON_WIDTH = 240;
  private static final int BUTTON_HEIGHT = 70;

  private final ApplicationContext context;
  /** Largeur de l'écran relevée à la construction, en pixels. */
  private final int width;
  /** Hauteur de l'écran relevée à la construction, en pixels. */
  private final int height;
  private final Rectangle startButton;
  private final Rectangle quitButton;
  
  public MenuView (ApplicationContext context) {
	this.context = Objects.requireNonNull(context);
	var screen = context.getScreenInfo();
    width = screen.width(); // Ne peut pas les réutiliser dans le constructeur ??
    height = screen.height(); // Ne peut pas les réutiliser dans le constructeur ??

    var x = (screen.width() - BUTTON_WIDTH) / 2;
    var y = screen.height() / 2;
    startButton = new Rectangle (x, y - 80, BUTTON_WIDTH, BUTTON_HEIGHT);
    quitButton = new Rectangle (x, y + 20, BUTTON_WIDTH, BUTTON_HEIGHT);
    super();
  }
  
  public void render () {
	context.renderFrame(this::draw);
  }
  
  private void draw(Graphics2D graphics) {
	Objects.requireNonNull(graphics);
    graphics.setColor(BACKGROUND);
    graphics.fillRect(0, 0, width, height);

    graphics.setColor(Color.WHITE);
    graphics.setFont(new Font("Arial", Font.BOLD, 42));
    drawCentered(graphics, "MULTITASK 2", height / 2 - 160);

    drawButton(graphics, startButton, "START");
    drawButton(graphics, quitButton, "QUIT");

    graphics.setFont(new Font("Arial", Font.PLAIN, 16));
    drawCentered(graphics, "S / SPACE: Start     Q / ESC: Quit", height / 2 + 150);
  }
  
  private static void drawButton(Graphics2D graphics, Rectangle bounds, String text) {
	Objects.requireNonNull(graphics);
	Objects.requireNonNull(bounds);
	Objects.requireNonNull(text);
    graphics.setColor(new Color(65, 105, 150));
    graphics.fillRoundRect(bounds.x, bounds.y, bounds.width, bounds.height, 18, 18);

    graphics.setColor(Color.WHITE);
    graphics.setFont(new Font("Arial", Font.BOLD, 24));
    var metrics = graphics.getFontMetrics();
    var x = bounds.x + (bounds.width - metrics.stringWidth(text)) / 2;
    var y = bounds.y + (bounds.height + metrics.getAscent()) / 2 - 4;
    graphics.drawString(text, x, y);
  }
  
  private void drawCentered (Graphics2D graphics, String text, int y) {
	var metrics = graphics.getFontMetrics();
	var x = (width - metrics.stringWidth(text)) / 2;
	graphics.drawString(text, x, y);
  }
  
  public boolean isStartButtonAt(int x, int y) {
    return startButton.contains(x, y);
  }

  public boolean isQuitButtonAt(int x, int y) {
    return quitButton.contains(x, y);
  }
  
}











