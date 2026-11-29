package multitask2.view.games;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.util.Objects;

import multitask2.model.games.Touch;

/** Draws the Touch mini-game, scaled to the available area. */
public final class TouchView implements GameView {
  private static final Color TARGET_COLOR = new Color(210, 213, 220);
  private static final Color PLAYER_COLOR = new Color(46, 204, 113);
  private final Touch touch;

  public TouchView(Touch touch) {
    this.touch = Objects.requireNonNull(touch);
    super();
  }

  @Override
  public void render(Graphics2D graphics, Rectangle area) {
    GameView.checkInput(graphics, touch, area);
    touch.setAspectRatio((double) area.width / area.height);

    drawTargets(graphics, area);
    graphics.setColor(PLAYER_COLOR);
    graphics.fill(toPixels(area, touch.playerX(), touch.playerY(), Touch.playerSize()));
  }

  private void drawTargets(Graphics2D graphics, Rectangle board) {
    for (var target : touch.targets()) {
      var bounds = toPixels(board, target.x(), target.y(), Touch.targetSize());
      graphics.setColor(TARGET_COLOR);
      graphics.setStroke(new BasicStroke(2));
      graphics.draw(bounds);
      drawCountdown(graphics, target.countdown(), bounds);
    }
  }

  private static void drawCountdown(Graphics2D graphics, int countdown, Rectangle bounds) {
    var text = String.valueOf(countdown);
    graphics.setColor(Color.WHITE);
    graphics.setFont(graphics.getFont().deriveFont(Font.BOLD, bounds.height * 0.6f));
    var metrics = graphics.getFontMetrics();
    var x = bounds.x + (bounds.width - metrics.stringWidth(text)) / 2;
    var y = bounds.y + (bounds.height + metrics.getAscent() - metrics.getDescent()) / 2;
    graphics.drawString(text, x, y);
  }

  /** Converts a block into a square of pixels, sized from the shorter side. */
  private static Rectangle toPixels(Rectangle board, double x, double y, double size) {
    var side = (int) (size * Math.min(board.width, board.height));
    return new Rectangle(board.x + (int) (x * board.width - side / 2.0),
        board.y + (int) (y * board.height - side / 2.0), side, side);
  }
}