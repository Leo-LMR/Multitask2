package multitask2.view;

import com.github.forax.zen.ApplicationContext;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.util.Objects;

public final class EndView {
    private static final Color BACKGROUND = new Color(24, 26, 32);
    private static final int BUTTON_WIDTH = 240;
    private static final int BUTTON_HEIGHT = 70;
    
    private final ApplicationContext context;
    private final int width;
    private final int height;
    private final int finalScore;
    private final Rectangle replayButton;
    private final Rectangle menuButton;
    
    public EndView(ApplicationContext context, int finalScore) {
        this.context = Objects.requireNonNull(context);
        this.finalScore = finalScore;
        var screen = context.getScreenInfo();
        width = screen.width();
        height = screen.height();
        
        var x = (width - BUTTON_WIDTH) / 2;
        var y = height / 2;
        replayButton = new Rectangle(x, y + 20, BUTTON_WIDTH, BUTTON_HEIGHT);
        menuButton = new Rectangle(x, y + 120, BUTTON_WIDTH, BUTTON_HEIGHT);
    }
    
    public void render() {
        context.renderFrame(this::draw);
    }
    
    private void draw(Graphics2D graphics) {
        graphics.setColor(BACKGROUND);
        graphics.fillRect(0, 0, width, height);
        
        graphics.setColor(Color.RED);
        graphics.setFont(new Font("Arial", Font.BOLD, 48));
        drawCentered(graphics, "GAME OVER", height / 2 - 160);
        
        graphics.setColor(Color.WHITE);
        graphics.setFont(new Font("Arial", Font.BOLD, 32));
        drawCentered(graphics, "Score : " + finalScore + " s", height / 2 - 60);
        
        drawButton(graphics, replayButton, "REJOUER");
        drawButton(graphics, menuButton, "MENU");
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
    
    private void drawCentered(Graphics2D graphics, String text, int y) {
        var metrics = graphics.getFontMetrics();
        var x = (width - metrics.stringWidth(text)) / 2;
        graphics.drawString(text, x, y);
    }
    
    public boolean isReplayButtonAt(int x, int y) { return replayButton.contains(x, y); }
    public boolean isMenuButtonAt(int x, int y) { return menuButton.contains(x, y); }
}