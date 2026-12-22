package multitask2.view.games;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Polygon;
import java.awt.Rectangle;
import java.util.Objects;

import multitask2.model.games.Fly;

public class FlyView implements GameView {
	private static final Color JOUEUR_COLOR = new Color(150, 0, 100);
	  private static final Color ROD_COLOR = new Color(210, 213, 220);

	  private final Fly fly;

	  public FlyView(Fly fly) {
	    this.fly = Objects.requireNonNull(fly);
	    super();
	  }
	
	@Override
	public void render(Graphics2D graphics, Rectangle area) {
		GameView.checkInput(graphics, fly, area);
		fly.setAspectRatio((double) area.width / area.height);
	}

}
